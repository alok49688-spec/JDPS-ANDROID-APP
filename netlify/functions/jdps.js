exports.handler = async (event) => {
  const endpoint = process.env.JDPS_APPS_SCRIPT_URL || "https://script.google.com/macros/s/AKfycbxG1q05hE0v4dr26QriCw_4KjUtjDS4Vffk6TpOQgBXaA4_CeJTBYY4Nv8MbsLrSzTH/exec";
  const key = process.env.JDPS_API_KEY;
  const headers = { "Content-Type": "application/json", "Cache-Control": "no-store" };
  if (!endpoint || !key) return { statusCode: 503, headers, body: JSON.stringify({ status: "error", message: "Portal backend is not configured. Set the required Netlify environment variables." }) };
  try {
    const method = event.httpMethod;
    const params = method === "GET" ? (event.queryStringParameters || {}) : JSON.parse(event.body || "{}");
    const action = String(params.action || "");
    const sessionToken = String(params.sessionToken || "");
    if (!action) return { statusCode: 400, headers, body: JSON.stringify({ status: "error", message: "Action is required." }) };
    const publicActions = new Set(["webLogin", "listMeetings", "submitHomework"]);\n    if (!publicActions.has(action) && !sessionToken) return { statusCode: 401, headers, body: JSON.stringify({ status: "error", message: "Please sign in to continue." }) };
    const url = new URL(endpoint);
    if (method === "GET") {
      url.searchParams.set("action", action);
      url.searchParams.set("key", key);
      for (const [k, v] of Object.entries(params)) if (k !== "action" && v != null) url.searchParams.set(k, String(v));
    }
    const response = await fetch(url.toString(), method === "POST" ? {
      method: "POST",
      headers: { "Content-Type": "text/plain;charset=utf-8" },
      body: JSON.stringify({ ...params, key, action })
    } : { method: "GET", redirect: "follow" });
    const body = await response.text();
    return { statusCode: response.status, headers, body };
  } catch (error) {
    return { statusCode: 502, headers, body: JSON.stringify({ status: "error", message: "Could not reach the JDPS backend." }) };
  }
};