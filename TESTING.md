# LuxSMS testing checklist

- [ ] First launch on API 23+.
- [ ] Grant and deny each requested runtime permission.
- [ ] Grant SMS role and verify default-handler status in Android Settings.
- [ ] Read existing SMS threads and open a conversation.
- [ ] Send a short SMS and a multipart SMS with an active SIM/carrier plan.
- [ ] Receive an SMS while LuxSMS is foregrounded and backgrounded.
- [ ] Confirm incoming messages are inserted into the system SMS provider.
- [ ] Search conversation addresses and previews.
- [ ] Grant Contacts permission, refresh, and test duplicate phone-number handling.
- [ ] Import and preview MP3/WAV/OGG audio where the device decoder supports it.
- [ ] Revoke permissions in Settings and verify the app remains usable without access.
- [ ] Test on at least one API 29+ device for SMS role behavior and API 33+ for notification permission.

This checklist is provided for device validation; it is not a claim that these tests have already been executed. Real SMS tests require a physical device, SIM, carrier service, and the app selected as the default SMS handler.
