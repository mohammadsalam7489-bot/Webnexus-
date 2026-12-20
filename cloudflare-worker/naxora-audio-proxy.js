/**
 * Ready-to-deploy Cloudflare Worker for private low-latency Naxora Music mirror racing.
 *
 * Deploy once on your free Cloudflare account:
 *   npx wrangler deploy cloudflare-worker/naxora-audio-proxy.js --name naxora-audio-proxy
 * Then add NAXORA_RESOLVER_URL="https://naxora-audio-proxy.<your-subdomain>.workers.dev"
 * to your build environment / GitHub Secrets so Naxora Music prioritizes your private edge resolver.
 */

const SAAVN_MIRRORS = [
  "https://saavn.sumit.co",
  "https://saavn.dev",
  "https://jiosaavn-api-privatecvc2.vercel.app"
];

const PIPED_MIRRORS = [
  "https://pipedapi.kavin.rocks",
  "https://api.piped.private.coffee",
  "https://pipedapi.adminforge.de"
];

async function raceUpstream(urls) {
  const controllers = urls.map(() => new AbortController());
  const attempts = urls.map(async (url, idx) => {
    const res = await fetch(url, {
      signal: controllers[idx].signal,
      headers: { "User-Agent": "NaxoraEdgeResolver/1.0" }
    });
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    const body = await res.text();
    if (!body || body.trim().length < 8) throw new Error("Empty body");
    return body;
  });
  try {
    const winner = await Promise.any(attempts);
    controllers.forEach((c) => c.abort());
    return new Response(winner, {
      status: 200,
      headers: {
        "Content-Type": "application/json; charset=utf-8",
        "Cache-Control": "public, max-age=180"
      }
    });
  } catch {
    return new Response(JSON.stringify({ error: "All mirrors busy" }), {
      status: 502,
      headers: { "Content-Type": "application/json" }
    });
  }
}

export default {
  async fetch(request) {
    const url = new URL(request.url);
    if (url.pathname === "/saavn/search") {
      const q = encodeURIComponent(url.searchParams.get("query") || "");
      const limit = encodeURIComponent(url.searchParams.get("limit") || "15");
      if (!q) return new Response("[]", { status: 400 });
      return raceUpstream(
        SAAVN_MIRRORS.map((m) => `${m}/api/search/songs?query=${q}&limit=${limit}`)
      );
    }

    if (url.pathname.startsWith("/yt/streams/")) {
      const videoId = encodeURIComponent(url.pathname.replace("/yt/streams/", "").trim());
      if (!videoId) return new Response("{}", { status: 400 });
      return raceUpstream(PIPED_MIRRORS.map((m) => `${m}/streams/${videoId}`));
    }

    return new Response(JSON.stringify({ service: "naxora-audio-proxy", ok: true }), {
      headers: { "Content-Type": "application/json" }
    });
  }
};
