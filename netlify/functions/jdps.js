exports.handler = async (event) => {
  const endpoint = process.env.JDPS_APPS_SCRIPT_URL;
  const key = process.env.JDPS_API_KEY;
  if (!endpoint || !key) return { statusCode: 503, headers: { "Content-Type": "application/json" }, body: JSON.stringify({ status: "error", message: "Portal backend is not configured. Set the required Netlify environment variables." }) };
  try {
    let params, method = event.httpMethod;
    if (method === "GET") params = event.queryStringParameters || {};
    else params = JSON.parse(event.body || "{}");
    const action = String(params.action || "");
    const role = String(params.role || "");
    const staffPassword = String(params.staffPassword || "");
    if (!action || !role || !staffPassword) return { statusCode: 400, headers: { "Content-Type": "application/json" }, body: JSON.stringify({ status: "error", message: "Missing action or staff credentials." }) };
    const url = new URL(endpoint);
    if (method === "GET") {
      url.searchParams.set("action", action); url.searchParams.set("key", key);
      url.searchParams.set("role", role); url.searchParams.set("staffPassword", staffPassword);
      for (const [k,v] of Object.entries(params)) if (!["action","key","role","staffPassword"].includes(k) && v != null) url.searchParams.set(k, String(v));
    }
    const response = await fetch(url.toString(), method === "POST" ? {
      method: "POST", headers: { "Content-Type": "text/plain;charset=utf-8" },
      body: JSON.stringify({ ...params, key, action, role, staffPassword })
    } : { method: "GET", redirect: "follow" });
    const body = await response.text();
    return { statusCode: response.status, headers: { "Content-Type": "application/json", "Cache-Control": "no-store" }, body };
  } catch (error) {
    return { statusCode: 502, headers: { "Content-Type": "application/json" }, body: JSON.stringify({ status: "error", message: "Could not reach the JDPS backend." }) };
  }
};