const { onRequest } = require("firebase-functions/v2/https");
const { defineSecret } = require("firebase-functions/params");

// Store your Gemini API key securely in Firebase Secrets (never inside the Android APK):
//   npx -y firebase-tools@latest functions:secrets:set GEMINI_API_KEY
const geminiApiKey = defineSecret("GEMINI_API_KEY");

const GEMINI_ENDPOINT =
  "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent";

async function callGemini(apiKey, prompt) {
  const response = await fetch(`${GEMINI_ENDPOINT}?key=${apiKey}`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      contents: [{ parts: [{ text: prompt }] }],
      generationConfig: { responseMimeType: "application/json" }
    })
  });

  if (!response.ok) {
    const errText = await response.text();
    throw new Error(`Gemini API error (${response.status}): ${errText}`);
  }

  const data = await response.json();
  const rawText = data?.candidates?.[0]?.content?.parts?.[0]?.text || "{}";
  return JSON.parse(rawText);
}

exports.generateIdeas = onRequest(
  { region: "asia-south1", secrets: [geminiApiKey] },
  async (req, res) => {
    try {
      const { niche, audience, platform, languageCode, topicHint } = req.body || {};
      const prompt = `Generate 3 content ideas in language "${languageCode || "en"}" for a creator in niche "${niche}", audience "${audience}", platform "${platform}", topic "${topicHint || niche}". Return JSON: {"ideas": [{"title": "", "hook": "", "description": "", "suggestedFormat": "", "callToAction": ""}]}`;
      const result = await callGemini(geminiApiKey.value(), prompt);
      res.status(200).json(result);
    } catch (error) {
      res.status(500).json({ error: error.message });
    }
  }
);

exports.generateCaptions = onRequest(
  { region: "asia-south1", secrets: [geminiApiKey] },
  async (req, res) => {
    try {
      const { topic, niche, platform, languageCode } = req.body || {};
      const prompt = `Generate social media copy in language "${languageCode || "en"}" for topic "${topic}" in niche "${niche}" on "${platform}". Return JSON: {"instagramCaption": "", "youtubeDescription": "", "reelsHooks": ["", "", ""], "hashtags": ["#tag1"], "callToAction": ""}`;
      const result = await callGemini(geminiApiKey.value(), prompt);
      res.status(200).json(result);
    } catch (error) {
      res.status(500).json({ error: error.message });
    }
  }
);
