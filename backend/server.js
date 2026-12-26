import express from 'express';
import cors from 'cors';

const app = express();
app.use(cors({ origin: process.env.ALLOWED_ORIGIN || '*' }));
app.use(express.json());

const CLIENT_ID = process.env.BLIZZARD_CLIENT_ID;
const CLIENT_SECRET = process.env.BLIZZARD_CLIENT_SECRET;
let token = null;
let tokenExpiresAt = 0;
const cache = new Map();

async function getToken() {
  if (!CLIENT_ID || !CLIENT_SECRET) throw new Error('Blizzard API credentials are not configured on the server.');
  if (token && Date.now() < tokenExpiresAt - 60_000) return token;
  const auth = Buffer.from(`${CLIENT_ID}:${CLIENT_SECRET}`).toString('base64');
  const response = await fetch('https://oauth.battle.net/token', {
    method: 'POST',
    headers: { Authorization: `Basic ${auth}`, 'Content-Type': 'application/x-www-form-urlencoded' },
    body: 'grant_type=client_credentials'
  });
  if (!response.ok) throw new Error(`Blizzard OAuth returned ${response.status}`);
  const data = await response.json();
  token = data.access_token;
  tokenExpiresAt = Date.now() + (data.expires_in || 86400) * 1000;
  return token;
}

async function blizzardGet(region, slug, endpoint = '') {
  const accessToken = await getToken();
  const namespace = `profile-forever-${region}`;
  const url = `https://${region}.api.blizzard.com/profile/wow/character/${slug}${endpoint}?namespace=${namespace}&locale=en_GB`;
  const response = await fetch(url, { headers: { Authorization: `Bearer ${accessToken}`, Accept: 'application/json' } });
  if (!response.ok) {
    const body = await response.text();
    const error = new Error(`Blizzard ${endpoint || 'profile'} returned ${response.status}`);
    error.status = response.status;
    error.details = body.slice(0, 500);
    throw error;
  }
  return response.json();
}

app.get('/health', (_req, res) => res.json({ ok: true, service: 'WoW Forever Companion API' }));

app.get('/api/character', async (req, res) => {
  try {
    const first = String(req.query.first || '').trim();
    const surname = String(req.query.surname || '').trim();
    const region = String(req.query.region || 'eu').toLowerCase();
    if (!first || !surname) return res.status(400).json({ error: 'first and surname are required' });
    if (!['eu', 'us', 'kr', 'tw'].includes(region)) return res.status(400).json({ error: 'Unsupported region' });
    const slug = `${first}-${surname}`.toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '').replace(/[^a-z0-9-]/g, '');
    const key = `${region}:${slug}`;
    const cached = cache.get(key);
    if (cached && Date.now() - cached.at < 5 * 60_000) return res.json({ ...cached.data, cached: true });

    const endpoints = ['', '/equipment', '/appearance', '/character-media', '/specializations', '/professions', '/achievements', '/achievements/statistics'];
    const settled = await Promise.allSettled(endpoints.map(path => blizzardGet(region, slug, path)));
    const names = ['profile', 'equipment', 'appearance', 'media', 'specializations', 'professions', 'achievements', 'statistics'];
    const data = { region, slug, fetchedAt: new Date().toISOString(), sources: {} };
    settled.forEach((result, index) => {
      const name = names[index];
      if (result.status === 'fulfilled') data[name] = result.value;
      else data.sources[name] = { available: false, status: result.reason?.status || null, message: result.reason?.message || 'Unavailable' };
    });
    if (!data.profile) {
      const missing = data.sources.profile;
      return res.status(missing?.status || 502).json({ error: missing?.message || 'Character profile unavailable', details: missing?.details || null, slug, region });
    }
    cache.set(key, { at: Date.now(), data });
    res.json(data);
  } catch (error) {
    res.status(error.status || 500).json({ error: error.message, details: error.details || null });
  }
});

const port = Number(process.env.PORT || 8080);
app.listen(port, () => console.log(`WoW Forever API listening on ${port}`));
