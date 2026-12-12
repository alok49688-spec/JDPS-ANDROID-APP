# JDPS PC Web Portal

Responsive browser portal for the existing JDPS staff app. The Android project is unchanged. This web client currently covers staff sign-in verification, teacher homework review, online-class scheduling/listing, and admin student-record viewing, using the existing Apps Script actions.

## Deploy with Netlify

1. Import this GitHub repository into Netlify.
2. Set **Base directory** to `web` only if using a separate web-only deployment. The Netlify function is in `netlify/functions`, so for this repository deploy from the repository root and publish directory `web`.
3. Add environment variables in Netlify:
   - `JDPS_APPS_SCRIPT_URL`: the existing Google Apps Script web-app endpoint.
   - `JDPS_API_KEY`: the server-side API key already configured for the school Apps Script.
4. Deploy, then open the Netlify site URL on a PC browser.

Do not put the Apps Script URL or API key in browser JavaScript. The serverless function keeps the API key on the server.

## Important limitations

- Staff credentials are passed to the existing Apps Script for verification. The web app does not create a new authentication system.
- The existing Android app has some local-only data (for example admission drafts/imported parent numbers). Those records do not automatically sync to the web portal.
- The current Apps Script must support the same actions used by Android: `listMeetings`, `saveMeeting`, `listHomework`, `getHomeworkFile` (if photo preview is added), and `list`. If an action is missing or role validation differs, that backend action must be updated before that page can work.
- Automated WhatsApp messaging, local-only records, and full parity with every Android screen are not included in this first web version.
- Use HTTPS and restrict access to authorized staff. Configure proper server-side authentication and role authorization before wider production use.
