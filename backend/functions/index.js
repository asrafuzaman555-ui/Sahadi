/**
 * REFERENCE CLOUD FUNCTIONS ONLY — Not deployed (Firebase setup declined).
 * Deploy with: firebase deploy --only functions
 */
const { onDocumentCreated } = require("firebase-functions/v2/firestore");
const { onSchedule } = require("firebase-functions/v2/scheduler");
const { onCall, HttpsError } = require("firebase-functions/v2/https");
const admin = require("firebase-admin");

admin.initializeApp();
const db = admin.firestore();

// 1. Dispatch FCM push notifications when a new message is written
exports.onMessageCreated = onDocumentCreated(
  "conversations/{convId}/messages/{msgId}",
  async (event) => {
    const msg = event.data?.data();
    if (!msg) return;

    const convSnap = await db.doc(`conversations/${event.params.convId}`).get();
    const conv = convSnap.data();
    if (!conv || !Array.isArray(conv.memberUids)) return;

    const recipients = conv.memberUids.filter((uid) => uid !== msg.senderUid);
    const tokens = [];

    for (const uid of recipients) {
      const devices = await db.collection(`device_sessions/${uid}/devices`).get();
      devices.forEach((doc) => {
        const token = doc.data().fcmToken;
        if (token) tokens.push(token);
      });
    }

    if (tokens.length > 0) {
      await admin.messaging().sendEachForMulticast({
        tokens,
        notification: {
          title: conv.title || "MakeChat",
          body: msg.type === "text" ? msg.body : `Sent a ${msg.type}`,
        },
        data: { conversationId: event.params.convId, messageId: event.params.msgId },
      });
    }
  }
);

// 2. Scheduled 24-hour status expiration cleanup
exports.purgeExpiredStatuses = onSchedule("every 60 minutes", async () => {
  const now = admin.firestore.Timestamp.now();
  const expired = await db.collection("statuses").where("expiresAt", "<=", now).limit(500).get();
  const batch = db.batch();
  expired.forEach((doc) => batch.delete(doc.ref));
  if (!expired.empty) await batch.commit();
});

// 3. Server-verified moderation review (requires admin custom claim)
exports.reviewAbuseReport = onCall(async (request) => {
  if (!request.auth || request.auth.token.admin !== true) {
    throw new HttpsError("permission-denied", "Admin privileges required.");
  }
  const { reportId, resolution } = request.data || {};
  if (!reportId || !resolution) {
    throw new HttpsError("invalid-argument", "reportId and resolution are required.");
  }
  await db.doc(`reports/${reportId}`).update({
    status: "reviewed",
    resolution,
    reviewedBy: request.auth.uid,
    reviewedAt: admin.firestore.FieldValue.serverTimestamp(),
  });
  return { ok: true };
});

// 4. Account deletion cascade
exports.deleteUserAccountData = onCall(async (request) => {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "Authentication required.");
  }
  const uid = request.auth.uid;
  await db.doc(`user_profiles/${uid}`).delete();
  await db.doc(`user_settings/${uid}`).delete();
  await db.doc(`encryption_public_keys/${uid}`).delete();
  await db.doc(`users/${uid}`).delete();
  await admin.auth().deleteUser(uid);
  return { deleted: true };
});
