require('dotenv').config();
const express = require('express');
const cors = require('cors');
const bodyParser = require('body-parser');

const app = express();
const PORT = process.env.PORT || 3000;

app.use(cors());
app.use(bodyParser.json({ limit: '50mb' }));
app.use(express.static('public'));

// Fetch the system API key so the client doesn't hardcode it
app.get('/api/config', (req, res) => {
  res.json({
    apiKey: process.env.OPENROUTER_API_KEY || ''
  });
});

// API Proxy Endpoint for OpenRouter and Local LLM (Ollama / LM Studio)
app.post('/api/chat', async (req, res) => {
  const { url, apiKey, model, messages, temperature, max_tokens, top_p, stream } = req.body;

  try {
    const headers = {
      'Content-Type': 'application/json',
    };

    // Use client key if provided, fallback to environment variable
    const finalApiKey = apiKey || process.env.OPENROUTER_API_KEY;

    if (finalApiKey) {
      headers['Authorization'] = `Bearer ${finalApiKey}`;
    }

    // Include typical OpenRouter headers if calling OpenRouter
    if (url && url.includes('openrouter.ai')) {
      headers['HTTP-Referer'] = 'https://github.com/athenacoree/laucher-';
      headers['X-Title'] = 'iOS Launcher AI Studio';
    }

    const payload = {
      model: model || 'openai/gpt-3.5-turbo',
      messages: messages || [],
      temperature: typeof temperature === 'number' ? temperature : 0.7,
      max_tokens: typeof max_tokens === 'number' ? max_tokens : 1000,
      top_p: typeof top_p === 'number' ? top_p : 1,
      stream: false // Keep it simple and non-streaming for high reliability
    };

    const targetUrl = url || 'https://openrouter.ai/api/v1/chat/completions';

    console.log(`Forwarding Chat Request to: ${targetUrl} [Model: ${payload.model}]`);

    const response = await fetch(targetUrl, {
      method: 'POST',
      headers: headers,
      body: JSON.stringify(payload)
    });

    if (!response.ok) {
      const errText = await response.text();
      return res.status(response.status).json({
        error: `API returned status ${response.status}`,
        details: errText
      });
    }

    const data = await response.json();
    return res.json(data);

  } catch (err) {
    console.error('Proxy request failed:', err);
    return res.status(500).json({
      error: 'Proxy request failed',
      message: err.message
    });
  }
});

// Start server
app.listen(PORT, () => {
  console.log(`iOS Launcher Server is running on http://localhost:${PORT}`);
});
