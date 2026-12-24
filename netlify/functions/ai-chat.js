const MODEL = "gemini-3.5-flash-lite";
const roster = [
  ["Class 3","9","PRASHANT KUMAR"],["Class 3","7","ADHIRAJ KUMAR"],["Class 3","11","ARYAN KUMAR"],["Class 3","10","ASTHA KUMARI"],["Class 3","3","SHIVAM KUMAR"],["Class 3","5","SHIVAM KUMAR"],["Class 3","13","SONALIKA KUMARI"],["Class 3","12","ABHAY KUMAR"],["Class 3","16","YASH RAJ"],["Class 3","8","BUSHRA KHANAM"],["Class 3","15","SARTHAK GUPTA"],["Class 3","4","MD RAIYAN AZAM"],["Class 3","6","SAHIL KUMAR"],["Class 3","2","SRISHTI KUMARI"],["Class 3","17","SURYA DEV"],["Class 3","1","NISHANT KUMAR"],
  ["Class 4","4","SATYAM KUMAR"],["Class 4","11","SHIVAM KUMAR"],["Class 4","10","UTKARSH KUMAR"],["Class 4","9","AYUSH KUMAR"],["Class 4","2","ADARSH KUMAR"],["Class 4","5","SAIM CHAURASIYA"],["Class 4","7","MD.ALI HUSSAIN"],["Class 4","6","PRATIK KUMAR"],["Class 4","8","AARTI KUMARI"],["Class 4","3","MAYANK KUMAR"],["Class 4","1","ARADHYA KUMARI"],
  ["Class 5","6","KAVYA KUMARI"],["Class 5","2","AYUSHI KUMARI"],["Class 5","7","SAMRITI KUMARI"],["Class 5","4","KRITIKA RANI"],["Class 5","5","NAINA SHREE"],["Class 5","1","SANJANA KUMARI"],["Class 5","3","SHREYA JAIN"],
  ["Class 6","3","AARADHYA PRIYANSHU"],["Class 6","6","AARADHYA KUMARI"],["Class 6","4","SATYAM KUMAR RAJ"],["Class 6","1","MD. ASHRAF HUSSAIN"],["Class 6","2","PURUSHOTTAM KUMAR"]
];
exports.handler = async (event) => {
  const headers = { "Content-Type":"application/json", "Cache-Control":"no-store" };
  if (event.httpMethod !== "POST") return {statusCode:405,headers,body:JSON.stringify({error:"POST required"})};
  const key = process.env.GEMINI_API_KEY;
  if (!key) return {statusCode:503,headers,body:JSON.stringify({error:"AI service is not configured yet. Set GEMINI_API_KEY in Netlify."})};
  try {
    const p = JSON.parse(event.body || "{}");
    if (p.role === "student") {
      const match = roster.some(([c,r,n]) => c===p.className && r===String(p.rollNumber||"").trim() && n===String(p.studentName||"").trim().toUpperCase());
      if (!match) return {statusCode:403,headers,body:JSON.stringify({error:"Student details could not be verified."})};
    } else if (p.role === "teacher") {
      if (!p.sessionToken || String(p.sessionToken).length < 20) return {statusCode:401,headers,body:JSON.stringify({error:"Please sign in as a teacher again."})};
    } else return {statusCode:403,headers,body:JSON.stringify({error:"This role is not allowed to use AI Help."})};
    if (!Array.isArray(p.messages) || p.messages.length===0 || p.messages.length>16) return {statusCode:400,headers,body:JSON.stringify({error:"Chat limit reached. Start a new chat."})};
    const contents = p.messages.map(m => ({role:m.role==="model"?"model":"user",parts:[{text:String(m.text||"").slice(0,5000)}]}));
    const systemText = p.role==="student"
      ? "You are JDPS school AI tutor for Classes 3 to 6. Return a well-structured Markdown lesson, not raw unformatted paragraphs. Start with a short clear definition, then use meaningful headings, short paragraphs, numbered steps where useful, bullet points for examples, and a final Remember/Quick Revision section. Use **bold** only for key terms. Keep language age-appropriate and match the student's English, Hindi or Hinglish. Avoid unnecessary separators, excessive length, emojis, and repeating the same explanation. For simple factual questions answer concisely; for concepts explain with a simple example. Never include image markdown or image URLs. Do not simply do all homework without teaching. Avoid adult, harmful or unrelated content. Never request personal information."
      : "You are JDPS teacher assistant. Return clean, well-structured Markdown with meaningful headings, bullets and numbered steps. Help with lesson plans, worksheets, question papers, explanations, notices and teaching activities. Use clear Hindi or English as requested. Do not claim access to school records or invent student data.";
    const response = await fetch("https://generativelanguage.googleapis.com/v1beta/models/"+MODEL+":generateContent?key="+encodeURIComponent(key), {
      method:"POST", headers:{"Content-Type":"application/json"},
      body:JSON.stringify({systemInstruction:{parts:[{text:systemText}]},contents,generationConfig:{temperature:0.5,maxOutputTokens:700}})
    });
    const data = await response.json();
    if (!response.ok) return {statusCode:response.status,headers,body:JSON.stringify({error:data.error?.message || "AI request failed"})};
    const answer = data.candidates?.[0]?.content?.parts?.map(x=>x.text||"").join("").trim();
    if (!answer) return {statusCode:502,headers,body:JSON.stringify({error:"AI returned an empty response."})};
    let images = [];
    if (p.role === "student" && answer.length > 0) {
      try {
        const topic = String(p.messages[p.messages.length - 1]?.text || "").slice(0,120);
        const imageQuery = encodeURIComponent(topic + " educational science diagram");
        const imageResponse = await fetch("https://commons.wikimedia.org/w/api.php?action=query&generator=search&gsrsearch=" + imageQuery + "&gsrnamespace=6&gsrlimit=2&prop=imageinfo&iiprop=url&iiurlwidth=720&format=json&origin=*");
        const imageData = await imageResponse.json();
        images = Object.values(imageData.query?.pages || {}).map(page => ({
          title: String(page.title || "").replace(/^File:/,""),
          url: page.imageinfo?.[0]?.thumburl || page.imageinfo?.[0]?.url || ""
        })).filter(item => item.url).slice(0,2);
      } catch (_) { images = []; }
    }
    return {statusCode:200,headers,body:JSON.stringify({text:answer,images})};
  } catch (e) {
    return {statusCode:400,headers,body:JSON.stringify({error:"Invalid AI request."})};
  }
};