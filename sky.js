/* Eumseong Bus Radar v3.10 — satu sistem cuaca live Open-Meteo.
   GPS pengguna, fallback Eumseong. Refresh ±10 menit, saat kembali
   terlihat bila basi, dan saat online kembali. Tanpa pohon/bukit/karakter. */
(function () {
  "use strict";
  var FALLBACK = { lat: 36.94, lon: 127.69, label: "Eumseong" };
  var CACHE_KEY = "eumseong-bus-weather-v3";
  var state = { code: 0, isDay: 1, cloud: 20, precip: 0, rain: 0, snow: 0,
    wind: 0, windDir: 0, temp: null, sunrise: null, sunset: null,
    lat: FALLBACK.lat, lon: FALLBACK.lon, label: FALLBACK.label,
    at: 0, live: false, fetchCount: 0 };
  try {
    var cached = JSON.parse(localStorage.getItem(CACHE_KEY) || "null");
    if (cached && typeof cached.code === "number") state = Object.assign(state, cached, { live: false, fetchCount: 0 });
  } catch (e) {}
  var canvas = document.getElementById("sky");
  var ctx = canvas && canvas.getContext("2d");
  var reduced = matchMedia("(prefers-reduced-motion: reduce)").matches;
  var particles = [];
  var clouds = [];
  var raf = 0;
  var lastFrame = 0;

  function seed() {
    particles = [];
    clouds = [];
    var n = state.snow > 0 ? 110 : state.rain > 0 || state.precip > 0 ? 130 : 55;
    for (var i = 0; i < n; i++) particles.push({
      x: Math.random(), y: Math.random(), r: Math.random() * 2 + .7,
      s: Math.random() * .8 + .35, o: Math.random() * .55 + .25
    });
    var cloudCount = Math.max(0, Math.round((state.cloud || 0) / 14));
    for (var j = 0; j < cloudCount; j++) clouds.push({
      x: Math.random(), y: .06 + Math.random() * .34,
      s: .65 + Math.random() * .9, v: .000012 + Math.random() * .000025
    });
  }
  function size() {
    if (!canvas) return;
    var dpr = Math.min(2, devicePixelRatio || 1);
    canvas.width = Math.round(innerWidth * dpr);
    canvas.height = Math.round((innerHeight + 288) * dpr);
  }
  function phase(now) {
    var sr = state.sunrise ? new Date(state.sunrise).getTime() : 0;
    var ss = state.sunset ? new Date(state.sunset).getTime() : 0;
    var t = now.getTime();
    if (sr && ss) {
      if (t < sr - 45 * 60000 || t > ss + 45 * 60000) return "night";
      if (t < sr + 60 * 60000) return "dawn";
      if (t > ss - 60 * 60000) return "dusk";
      return "day";
    }
    return state.isDay ? "day" : "night";
  }
  function palette(p) {
    if (state.snow > 0) return ["#8fa9bd", "#dbe7f0", "#f4f8fb"];
    if (state.rain > 0 || state.precip > 0) return ["#42566b", "#7d94a9", "#b8c7d2"];
    if (state.code === 45 || state.code === 48) return ["#778695", "#aebbc5", "#d7dee3"];
    if ((state.cloud || 0) > 75) return p === "night" ? ["#101b2b", "#26364c", "#3a4b61"] : ["#6f8aa3", "#b7c9d8", "#eef3f6"];
    return {
      dawn: ["#7d739f", "#e8a37c", "#f8e3c8"],
      day: ["#3d94d6", "#a9dcf7", "#fdf6e3"],
      dusk: ["#514b7d", "#c96f63", "#f6c39a"],
      night: ["#081426", "#1d3152", "#334a68"]
    }[p];
  }
  function draw(nowMs) {
    if (!ctx || !canvas) return;
    if (!reduced && document.hidden) { raf = 0; return; }
    if (!reduced && nowMs - lastFrame < 33) { raf = requestAnimationFrame(draw); return; }
    lastFrame = nowMs || 0;
    var dpr = Math.min(2, devicePixelRatio || 1);
    var W = innerWidth, H = innerHeight + 288;
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    var now = new Date();
    var p = phase(now);
    var cols = palette(p);
    var g = ctx.createLinearGradient(0, 0, 0, H);
    g.addColorStop(0, cols[0]); g.addColorStop(.55, cols[1]); g.addColorStop(1, cols[2]);
    ctx.fillStyle = g; ctx.fillRect(0, 0, W, H);

    var sr = state.sunrise ? new Date(state.sunrise).getTime() : now.setHours(7, 30, 0, 0);
    var ss = state.sunset ? new Date(state.sunset).getTime() : now.setHours(17, 30, 0, 0);
    var t = Math.max(0, Math.min(1, (Date.now() - sr) / Math.max(1, ss - sr)));
    var ox = W * (.12 + .76 * t);
    var oy = 96 + innerHeight * (p === "night" ? .14 : .34 - .22 * Math.sin(Math.PI * t));
    var glow = ctx.createRadialGradient(ox, oy, 2, ox, oy, innerHeight * .38);
    glow.addColorStop(0, p === "night" ? "rgba(253,246,216,.55)" : "rgba(255,225,130,.75)");
    glow.addColorStop(1, "rgba(255,225,130,0)");
    ctx.fillStyle = glow; ctx.fillRect(0, 0, W, H);
    ctx.fillStyle = p === "night" ? "#fdf6d8" : "#ffd94d";
    ctx.beginPath(); ctx.arc(ox, oy, 24, 0, 7); ctx.fill();
    if (p === "night") {
      ctx.fillStyle = cols[0];
      ctx.beginPath(); ctx.arc(ox + 10, oy - 7, 21, 0, 7); ctx.fill();
      if ((state.cloud || 0) < 45) {
        ctx.fillStyle = "rgba(255,255,255,.85)";
        for (var i = 0; i < 70; i++) ctx.fillRect((i * 137.5) % W, 96 + (i * 89.3) % (innerHeight * .62), 1.6, 1.6);
      }
    }
    clouds.forEach(function (c) {
      var cx = c.x * (W + 260) - 130, cy = 96 + c.y * innerHeight, s = c.s;
      ctx.fillStyle = p === "night" ? "rgba(180,198,220,.20)" : "rgba(255,255,255,.52)";
      ctx.beginPath();
      ctx.ellipse(cx, cy, 66 * s, 22 * s, 0, 0, 7);
      ctx.ellipse(cx + 42 * s, cy + 7 * s, 46 * s, 18 * s, 0, 0, 7);
      ctx.ellipse(cx - 44 * s, cy + 8 * s, 42 * s, 16 * s, 0, 0, 7);
      ctx.fill();
      if (!reduced) { c.x += c.v * (1 + (state.wind || 0) / 18); if (c.x > 1.15) c.x = -.15; }
    });
    var rainy = state.rain > 0 || state.precip > 0 || [51,53,55,61,63,65,66,67,80,81,82,95,96,99].includes(state.code);
    var snowy = state.snow > 0 || [71,73,75,77,85,86].includes(state.code);
    var foggy = state.code === 45 || state.code === 48;
    particles.forEach(function (pt) {
      var x = pt.x * W, y = pt.y * H;
      if (rainy) {
        var slant = Math.sin((state.windDir || 0) * Math.PI / 180) * 5;
        ctx.strokeStyle = "rgba(220,238,255," + pt.o + ")";
        ctx.lineWidth = 1.4; ctx.beginPath(); ctx.moveTo(x, y); ctx.lineTo(x + slant, y + 15); ctx.stroke();
        if (!reduced) { pt.y += .012 * pt.s; pt.x += slant / Math.max(W, 1) * .35; }
      } else if (snowy) {
        ctx.fillStyle = "rgba(255,255,255," + (pt.o + .25) + ")";
        ctx.beginPath(); ctx.arc(x, y, pt.r + 1, 0, 7); ctx.fill();
        if (!reduced) { pt.y += .0022 * pt.s; pt.x += Math.sin(y / 45) * .00035; }
      } else if (!foggy && p === "night" && (state.cloud || 0) < 45) {
        ctx.fillStyle = "rgba(255,255,255," + pt.o + ")";
        ctx.fillRect(x, y, 1.5, 1.5);
      }
      if (pt.y > 1.03) { pt.y = -.03; pt.x = Math.random(); }
      if (pt.x > 1.03) pt.x = -.03;
      if (pt.x < -.03) pt.x = 1.03;
    });
    if (foggy) {
      for (var f = 0; f < 5; f++) {
        ctx.fillStyle = "rgba(235,242,246," + (.10 + f * .025) + ")";
        var fy = 96 + innerHeight * (.28 + f * .13) + (reduced ? 0 : Math.sin(nowMs / 2400 + f) * 8);
        ctx.beginPath(); ctx.ellipse(W / 2, fy, W * .72, 34 + f * 7, 0, 0, 7); ctx.fill();
      }
    }
    if ([95,96,99].includes(state.code) && !reduced && Math.floor(nowMs / 4200) % 3 === 0 && (nowMs % 4200) < 110) {
      ctx.fillStyle = "rgba(255,255,235,.20)"; ctx.fillRect(0, 0, W, H);
    }
    if (!reduced) raf = requestAnimationFrame(draw);
  }
  function start() { if (!raf) raf = requestAnimationFrame(draw); }
  function label() {
    var el = document.getElementById("weatherPill");
    if (!el) return;
    var names = {0:"cerah",1:"sebagian cerah",2:"berawan sebagian",3:"berawan",45:"berkabut",48:"kabut membeku",
      51:"gerimis",53:"gerimis",55:"gerimis lebat",61:"hujan ringan",63:"hujan",65:"hujan lebat",
      71:"salju ringan",73:"salju",75:"salju lebat",80:"hujan sesaat",81:"hujan sesaat",82:"hujan lebat",
      85:"salju sesaat",86:"salju lebat",95:"badai petir",96:"badai petir",99:"badai petir"};
    var time = state.at ? new Date(state.at).toLocaleTimeString("id-ID", {hour:"2-digit",minute:"2-digit"}) : "--:--";
    el.textContent = state.at
      ? (state.temp == null ? "" : Math.round(state.temp) + "°C ") +
        (names[state.code] || "cuaca") + " · " + state.label + " · " +
        (state.live ? "live " + time : "cache " + time + ", belum live")
      : "Cuaca belum termuat";
    el.title = state.live ? "Cuaca live. Ketuk untuk memperbarui." : "Cuaca cache, belum live. Ketuk untuk memperbarui.";
    el.classList.toggle("weather-live", Boolean(state.live));
    el.classList.toggle("weather-cache", !state.live);
  }
  function apply(data, lat, lon, place) {
    var c = data.current || {}, d = data.daily || {};
    state = Object.assign(state, {
      code: c.weather_code || 0, isDay: c.is_day, cloud: c.cloud_cover || 0,
      precip: c.precipitation || 0, rain: (c.rain || 0) + (c.showers || 0),
      snow: c.snowfall || 0, wind: c.wind_speed_10m || 0,
      windDir: c.wind_direction_10m || 0, temp: c.temperature_2m,
      sunrise: d.sunrise && d.sunrise[0], sunset: d.sunset && d.sunset[0],
      lat: lat, lon: lon, label: place, at: Date.now(), live: true
    });
    try { localStorage.setItem(CACHE_KEY, JSON.stringify(state)); } catch (e) {}
    seed(); label(); start();
    window.dispatchEvent(new CustomEvent("busweatherchange",{detail:Object.assign({},state)}));
  }
  function fetchWeather(lat, lon, place) {
    state.fetchCount++;
    var url = "https://api.open-meteo.com/v1/forecast?latitude=" + lat + "&longitude=" + lon +
      "&current=temperature_2m,weather_code,is_day,cloud_cover,precipitation,rain,showers,snowfall,wind_speed_10m,wind_direction_10m" +
      "&daily=sunrise,sunset&timezone=auto&forecast_days=1";
    return fetch(url).then(function (r) {
      if (!r.ok) throw new Error("HTTP " + r.status);
      return r.json();
    }).then(function (data) { apply(data, lat, lon, place); })
      .catch(function () { state.live = false; label(); start(); });
  }
  function refresh(force) {
    if (!force && state.live && Date.now() - state.at < 120000) return Promise.resolve();
    if (navigator.geolocation) {
      return new Promise(function (resolve) {
        navigator.geolocation.getCurrentPosition(function (pos) {
          fetchWeather(pos.coords.latitude.toFixed(4), pos.coords.longitude.toFixed(4), "lokasimu").then(resolve);
        }, function () {
          fetchWeather(FALLBACK.lat, FALLBACK.lon, FALLBACK.label).then(resolve);
        }, { timeout: 6000, maximumAge: 600000 });
      });
    }
    return fetchWeather(FALLBACK.lat, FALLBACK.lon, FALLBACK.label);
  }
  size(); seed(); label(); start(); refresh(true);
  setInterval(function () { refresh(true); }, 600000);
  document.addEventListener("visibilitychange", function () {
    if (!document.hidden) { start(); if (Date.now() - state.at > 120000) refresh(true); }
  });
  addEventListener("online", function () { refresh(true); });
  addEventListener("resize", function () { size(); seed(); start(); });
  if (window.visualViewport) visualViewport.addEventListener("resize", function () { size(); start(); });
  window.BusWeather = { refresh: refresh, state: function () { return Object.assign({}, state); } };
})();
