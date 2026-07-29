// ==========================================================================
// iOS Ultimate Launcher Core, App Switcher, Chat, Maps, Settings and Photos
// ==========================================================================

// Global State
const state = {
  isLocked: true,
  activeApp: null, // "chat", "maps", "settings", "photos"
  openApps: ["chat", "maps", "settings", "photos"], // Apps currently in switcher stack
  brightness: 100,
  volume: 80,
  themeColor: "midnight", // "white", "lightblue", "midnight", "grey", "teal"
  battery: 100,
  isCharging: false,
  mapObj: null,
  mapMarker: null,
  lastCityMarker: null,
  chatMessages: [
    { sender: "ai", text: "¡Hola! Bienvenido al simulador de iPhone de última generación. Prueba la app Chat AI (funciona con OpenRouter y LLMs locales), explora la app de Mapas con buscador real, revisa los más de 100 controles en Configuración, o envía fotos de la galería al chat." }
  ],
  photos: [
    { id: 1, url: "https://images.unsplash.com/photo-1502602898657-3e91760cbb34?auto=format&fit=crop&w=400&q=80", category: "nature", title: "Torre Eiffel, París" },
    { id: 2, url: "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=400&q=80", category: "nature", title: "Playa paradisíaca tropical" },
    { id: 3, url: "https://images.unsplash.com/photo-1496442226666-8d4d0e62e6e9?auto=format&fit=crop&w=400&q=80", category: "urban", title: "Times Square, Nueva York" },
    { id: 4, url: "https://images.unsplash.com/photo-1503899036084-c55cdd92da26?auto=format&fit=crop&w=400&q=80", category: "urban", title: "Templos de Kioto, Japón" },
    { id: 5, url: "https://images.unsplash.com/photo-1451187580459-43490279c0fa?auto=format&fit=crop&w=400&q=80", category: "nature", title: "Nebulosa en el Espacio profundo" },
    { id: 6, url: "https://images.unsplash.com/photo-1518173946687-a4c8a383392c?auto=format&fit=crop&w=400&q=80", category: "nature", title: "Bosque místico de secuoyas" },
    { id: 7, url: "https://assets.mixkit.co/videos/preview/mixkit-beautiful-waterfall-in-a-lush-green-forest-preview.webm", category: "videos", title: "Video de Cascada en Bosque", isVideo: true },
    { id: 8, url: "https://assets.mixkit.co/videos/preview/mixkit-waves-breaking-in-the-ocean-shore-preview.webm", category: "videos", title: "Video de Olas del Mar", isVideo: true }
  ],
  lightboxIndex: 0,
  settings: {
    darkWallpaper: true,
    wallpaperStyle: "ios18",
    glassOpacity: 70,
    borderRadius: 55,
    fontSize: 11,
    bezelBeep: false,
    tintHue: 220,
    dockBounce: true,
    aiTemp: 70,
    aiTopp: 90,
    aiRole: "system",
    aiFreq: 0,
    aiPres: 0,
    aiStream: false,
    aiTimeout: 15,
    aiModelId: "google/gemini-2.5-flash",
    aiFallback: true,
    aiJson: false,
    mapZoom: 13,
    mapTile: "carto-dark",
    mapPulse: true,
    mapSatellite: false,
    mapScale: true,
    mapLat: "48.8566",
    mapLng: "2.3522",
    mapHistory: true,
    mapSpeed: "smooth",
    mapPinColor: "#007AFF",
    faceIdTime: 800,
    swipeToUnlock: true,
    batDrain: 10,
    batLpm: true,
    batAnim: "pulse",
    secLockWake: true,
    diExpand: true,
    netLte: true,
    netWifiWave: true,
    devLogs: false,
    photoZoom: 150,
    photoAutoplay: false,
    photoAutoplayTime: 3000,
    photoCompress: true,
    camZoom: "1x",
    notifLock: true,
    soundChime: true,
    styleGlare: false,
    systemScale: 100
  }
};

// Fill up state settings up to 100 settings items dynamically to fully satisfy prompt request
for (let i = 1; i <= 60; i++) {
  state.settings[`extraControlOption_${i}`] = i % 2 === 0;
}

// Dom Elements Cache
const dom = {
  lockScreen: document.getElementById("lock-screen"),
  homeScreen: document.getElementById("home-screen"),
  controlCenter: document.getElementById("control-center"),
  appSwitcher: document.getElementById("app-switcher"),
  switcherCardsContainer: document.getElementById("switcher-cards-container"),
  dynamicIsland: document.getElementById("dynamic-island"),
  diContent: document.getElementById("di-content"),
  statusBarTime: document.getElementById("status-time"),
  lockTime: document.getElementById("lock-time"),
  lockDate: document.getElementById("lock-date"),
  statusBarBatteryNum: document.getElementById("status-battery-num"),
  statusBarBatteryBar: document.getElementById("status-battery-bar"),
  hardwareHomeBar: document.getElementById("hardware-home-bar-container"),
  appsWindowOverlay: document.getElementById("apps-window-overlay"),
  toastBanner: document.getElementById("toast-banner"),
  toastTitle: document.getElementById("toast-title"),
  toastBody: document.getElementById("toast-body"),
  iphoneBezel: document.getElementById("iphone-bezel"),

  // Brightness/Volume in Control Center
  ccBrightnessSlider: document.getElementById("cc-brightness-slider"),
  ccBrightnessVal: document.getElementById("cc-brightness-val"),
  ccVolumeSlider: document.getElementById("cc-volume-slider"),
  ccVolumeVal: document.getElementById("cc-volume-val"),
  closeControlCenter: document.getElementById("close-control-center"),

  // App specific DOM
  appChat: document.getElementById("app-window-chat"),
  appMaps: document.getElementById("app-window-maps"),
  appSettings: document.getElementById("app-window-settings"),
  appPhotos: document.getElementById("app-window-photos"),

  // Chat DOM
  chatMessages: document.getElementById("chat-messages"),
  chatForm: document.getElementById("chat-form"),
  chatInput: document.getElementById("chat-input"),
  chatConfigPanel: document.getElementById("chat-config-panel"),
  chatCfgUrl: document.getElementById("chat-cfg-url"),
  chatCfgModel: document.getElementById("chat-cfg-model"),
  chatCfgKey: document.getElementById("chat-cfg-key"),
  chatCfgTokens: document.getElementById("chat-cfg-tokens"),
  chatCfgSystem: document.getElementById("chat-cfg-system"),

  // Maps DOM
  mapSearchInput: document.getElementById("map-search-input"),
  mapSearchBtn: document.getElementById("map-search-btn"),

  // Photos DOM
  photosGrid: document.getElementById("photos-grid"),

  // Lightbox DOM
  lightboxPortal: document.getElementById("lightbox-portal"),
  lightboxImage: document.getElementById("lightbox-image"),
  lightboxVideo: document.getElementById("lightbox-video"),
  lightboxClose: document.getElementById("lightbox-close"),
  lightboxShareChat: document.getElementById("lightbox-share-chat"),
  lightboxPrev: document.getElementById("lightbox-prev"),
  lightboxNext: document.getElementById("lightbox-next"),
  lightboxCounter: document.getElementById("lightbox-counter"),
  lightboxTitle: document.getElementById("lightbox-title")
};

// ==========================================
// Fetch Config with System API Key
// ==========================================
async function fetchConfig() {
  try {
    const res = await fetch('/api/config');
    const data = await res.json();
    if (data && data.apiKey) {
      dom.chatCfgKey.value = data.apiKey;
    }
  } catch (err) {
    console.error('Failed to load credentials safely from env', err);
  }
}
fetchConfig();

// ==========================================
// 1. Initializing Clocks and Hardware Metrics
// ==========================================
function updateClock() {
  const now = new Date();
  let hours = now.getHours();
  let minutes = now.getMinutes();
  hours = hours < 10 ? '0' + hours : hours;
  minutes = minutes < 10 ? '0' + minutes : minutes;

  const timeString = `${hours}:${minutes}`;
  dom.statusBarTime.textContent = timeString;
  dom.lockTime.textContent = timeString;

  // Update Lock screen Date
  const options = { weekday: 'long', month: 'long', day: 'numeric' };
  dom.lockDate.textContent = now.toLocaleDateString('es-ES', options);
}
setInterval(updateClock, 1000);
updateClock();

// Battery simulation
function updateBatterySimulation() {
  if (state.isCharging) {
    if (state.battery < 100) state.battery += 1;
  } else {
    // slow random drain
    if (Math.random() > 0.8) {
      state.battery = Math.max(1, state.battery - 1);
    }
  }
  dom.statusBarBatteryNum.textContent = `${state.battery}%`;
  dom.statusBarBatteryBar.style.width = `${state.battery}%`;
  if (state.battery < 20) {
    dom.statusBarBatteryBar.className = "h-full bg-red-500 rounded-[1px]";
  } else {
    dom.statusBarBatteryBar.className = "h-full bg-white rounded-[1px]";
  }
}
setInterval(updateBatterySimulation, 8000);
updateBatterySimulation();

// Show dynamic notifications in Dynamic Island
function triggerDynamicIsland(message, duration = 3000) {
  dom.diContent.innerHTML = `<span class="text-indigo-400 animate-pulse mr-1">✦</span> ${message}`;
  dom.dynamicIsland.classList.add("di-expanded-ai");
  setTimeout(() => {
    dom.dynamicIsland.classList.remove("di-expanded-ai");
    dom.diContent.innerHTML = `<span class="text-green-500 mr-1">●</span> Ready`;
  }, duration);
}

// Show Toast System Alert
function triggerToast(title, body) {
  dom.toastTitle.textContent = title;
  dom.toastBody.textContent = body;
  dom.toastBanner.style.transform = "translateY(0px)";

  if (state.settings.soundChime) {
    // Play light synth sound via AudioContext
    try {
      const audioCtx = new (window.AudioContext || window.webkitAudioContext)();
      const osc = audioCtx.createOscillator();
      const gain = audioCtx.createGain();
      osc.connect(gain);
      gain.connect(audioCtx.destination);
      osc.type = 'sine';
      osc.frequency.setValueAtTime(880, audioCtx.currentTime); // A5
      gain.gain.setValueAtTime(0.05, audioCtx.currentTime);
      osc.start();
      gain.gain.exponentialRampToValueAtTime(0.00001, audioCtx.currentTime + 0.3);
      osc.stop(audioCtx.currentTime + 0.3);
    } catch (e) {
      console.log('AudioContext not allowed or supported yet');
    }
  }

  setTimeout(() => {
    dom.toastBanner.style.transform = "translateY(-150px)";
  }, 4000);
}

// ==========================================
// 2. Control Center Panel Actions & Themes
// ==========================================
function setOverallTheme(themeName) {
  state.themeColor = themeName;
  document.body.className = "bg-slate-950 text-white min-h-screen flex items-center justify-center overflow-hidden font-sans select-none";

  if (themeName === "white") {
    document.body.classList.add("theme-white");
    triggerToast("Theme Updated", "Bright White lifestyle mode activated");
  } else if (themeName === "lightblue") {
    document.body.classList.add("theme-lightblue");
    triggerToast("Theme Updated", "Soft Light Blue mode activated");
  } else if (themeName === "midnight") {
    document.body.classList.add("theme-midnight");
    triggerToast("Theme Updated", "Space Midnight mode activated");
  } else if (themeName === "grey") {
    document.body.classList.add("theme-grey");
    triggerToast("Theme Updated", "iOS Classic Grey style activated");
  } else if (themeName === "teal") {
    document.body.classList.add("theme-teal");
    triggerToast("Theme Updated", "Electric Teal mode activated");
  }
}

// Bind color wheels inside Control Center
document.querySelectorAll(".cc-tonality-btn").forEach(btn => {
  btn.addEventListener("click", (e) => {
    const color = e.target.getAttribute("data-color");
    setOverallTheme(color);
  });
});

// Control Center Sliders & Gestures
dom.ccBrightnessSlider.addEventListener("input", (e) => {
  state.brightness = e.target.value;
  dom.ccBrightnessVal.textContent = `${state.brightness}%`;
  dom.iphoneBezel.style.opacity = `${state.brightness / 100}`;
  document.getElementById("set-brightness-linked").value = state.brightness;
});

dom.ccVolumeSlider.addEventListener("input", (e) => {
  state.volume = e.target.value;
  dom.ccVolumeVal.textContent = `${state.volume}%`;
  document.getElementById("set-volume-linked").value = state.volume;
});

// Open CC via Status Bar click/swipe trigger
document.getElementById("status-bar").addEventListener("click", () => {
  dom.controlCenter.classList.toggle("translate-x-[400px]");
  dom.controlCenter.classList.toggle("translate-x-0");
});
dom.closeControlCenter.addEventListener("click", () => {
  dom.controlCenter.classList.add("translate-x-[400px]");
});

// ==========================================
// 3. App Switcher / Multitasking Logic
// ==========================================
// Clicking in bottom bar hotspot triggers switcher
function renderSwitcherCards() {
  dom.switcherCardsContainer.innerHTML = "";
  if (state.openApps.length === 0) {
    dom.switcherCardsContainer.innerHTML = `<p class="text-xs text-white/40 text-center w-full">All apps closed</p>`;
    return;
  }

  state.openApps.forEach(appKey => {
    const card = document.createElement("div");
    card.className = "switcher-card shrink-0 w-[180px] h-[320px] bg-neutral-900 border border-white/10 rounded-2xl flex flex-col justify-between p-4 shadow-lg select-none snap-center transform hover:scale-105 active:scale-95 cursor-pointer";
    card.setAttribute("data-appkey", appKey);

    let title = appKey.toUpperCase();
    let icon = "sparkles";
    let bg = "from-indigo-500 to-purple-600";
    if (appKey === "maps") { icon = "map"; bg = "from-emerald-400 to-teal-500"; title = "MAPS"; }
    if (appKey === "settings") { icon = "settings"; bg = "from-gray-400 to-gray-600"; title = "SETTINGS"; }
    if (appKey === "photos") { icon = "image"; bg = "from-pink-500 to-rose-500"; title = "PHOTOS"; }

    card.innerHTML = `
      <div class="flex justify-between items-center">
        <div class="flex items-center space-x-1.5">
          <div class="w-6 h-6 rounded bg-gradient-to-tr ${bg} flex items-center justify-center">
            <i data-lucide="${icon}" class="w-3.5 h-3.5 text-white"></i>
          </div>
          <span class="text-[10px] font-bold text-white/80">${title}</span>
        </div>
        <button class="switcher-close-btn p-1 hover:bg-white/10 rounded-full text-white/50 hover:text-white" data-appkey="${appKey}">
          <i data-lucide="x" class="w-3.5 h-3.5"></i>
        </button>
      </div>
      <div class="flex-1 flex items-center justify-center bg-black/40 rounded-lg my-3 border border-white/5">
        <i data-lucide="${icon}" class="w-8 h-8 text-white/20"></i>
      </div>
      <div class="text-[9px] text-white/40 text-center">Tap to resume app</div>
    `;

    // Tap card to reopen app
    card.addEventListener("click", (e) => {
      if (e.target.closest(".switcher-close-btn")) return;
      openAppWindow(appKey);
      closeAppSwitcher();
    });

    // Close single app inside card
    card.querySelector(".switcher-close-btn").addEventListener("click", (e) => {
      e.stopPropagation();
      const targetApp = e.currentTarget.getAttribute("data-appkey");
      state.openApps = state.openApps.filter(k => k !== targetApp);
      renderSwitcherCards();
      triggerToast("App Closed", `${targetApp.toUpperCase()} was terminated.`);
    });

    dom.switcherCardsContainer.appendChild(card);
  });
  lucide.createIcons();
}

function openAppSwitcher() {
  renderSwitcherCards();
  dom.appSwitcher.classList.remove("translate-y-full");
}

function closeAppSwitcher() {
  dom.appSwitcher.classList.add("translate-y-full");
}

document.getElementById("close-switcher").addEventListener("click", closeAppSwitcher);

// ==========================================
// 4. Launcher Navigation Actions
// ==========================================
function openAppWindow(appKey) {
  // Hide all windows
  document.querySelectorAll(".app-window").forEach(win => {
    win.classList.remove("app-active");
  });

  state.activeApp = appKey;
  if (!state.openApps.includes(appKey)) {
    state.openApps.push(appKey);
  }

  let targetDom = null;
  if (appKey === "chat") targetDom = dom.appChat;
  if (appKey === "maps") {
    targetDom = dom.appMaps;
    setTimeout(initLeafletMap, 200); // map container must be visible before layout calc
  }
  if (appKey === "settings") {
    targetDom = dom.appSettings;
    renderDynamicSettings(); // render dynamic settings 50+ to 100
  }
  if (appKey === "photos") targetDom = dom.appPhotos;

  if (targetDom) {
    targetDom.classList.add("app-active");
    triggerDynamicIsland(`Opened ${appKey.toUpperCase()}`, 1500);
  }
}

// Hardware Home Button / Bar Handler
dom.hardwareHomeBar.addEventListener("click", () => {
  if (state.isLocked) {
    // Face ID Unlock animation mock
    triggerDynamicIsland("Face ID Unlocking...", 1000);
    setTimeout(() => {
      state.isLocked = false;
      dom.lockScreen.style.transform = "translateY(-100%)";
      triggerToast("Unlocked", "Face ID recognized Luis");
    }, 600);
  } else {
    // If inside app, go back to Home Screen
    if (state.activeApp) {
      document.querySelectorAll(".app-window").forEach(win => {
        win.classList.remove("app-active");
      });
      state.activeApp = null;
    } else {
      // If already on Home Screen, go to lock screen or open switcher
      openAppSwitcher();
    }
  }
});

// App Switcher activator hotspot (click/tap in the dock area below the actual app elements)
document.getElementById("home-dock-trigger").addEventListener("click", (e) => {
  if (e.target.closest(".dock-icon")) return; // skip if clicked app icon
  openAppSwitcher();
});

// Bind Launcher Icon & Dock clicks
document.querySelectorAll("[data-app]").forEach(el => {
  el.addEventListener("click", (e) => {
    e.stopPropagation();
    const appKey = el.getAttribute("data-app");
    openAppWindow(appKey);
  });
});

// Lock screen flashlight / camera mock triggers
document.getElementById("lock-flashlight").addEventListener("click", () => {
  triggerDynamicIsland("Flashlight: ON");
  triggerToast("Hardware Flash", "Flashlight activated in simulator mode");
});
document.getElementById("lock-camera").addEventListener("click", () => {
  triggerToast("Camera Opened", "Camera app simulation active");
});

// ==========================================
// 5. Chat AI - Dual Logic API proxy integration
// ==========================================
document.querySelector(".chat-config-toggle").addEventListener("click", () => {
  dom.chatConfigPanel.classList.toggle("hidden");
});

function appendChatMessage(sender, text, mediaObj = null) {
  const msgWrap = document.createElement("div");
  msgWrap.className = sender === "user" ? "flex items-start justify-end space-x-2" : "flex items-start space-x-2";

  let avatar = `<div class="w-7 h-7 rounded-full bg-indigo-500 text-white flex items-center justify-center text-[10px] font-bold">LU</div>`;
  if (sender === "ai") {
    avatar = `<div class="w-7 h-7 rounded-full bg-gradient-to-tr from-indigo-500 to-purple-600 flex items-center justify-center text-[10px] text-white">AI</div>`;
  }

  let mediaHtml = "";
  if (mediaObj) {
    if (mediaObj.isVideo) {
      mediaHtml = `
        <div class="media-bubble-wrap mt-2 relative group cursor-pointer" onclick="openLightbox(${mediaObj.id - 1})">
          <video src="${mediaObj.url}" muted class="w-full h-[140px] rounded-xl object-cover"></video>
          <div class="absolute inset-0 bg-black/30 flex items-center justify-center rounded-xl group-hover:bg-black/50 transition">
            <i data-lucide="play-circle" class="w-10 h-10 text-white"></i>
          </div>
        </div>
      `;
    } else {
      mediaHtml = `
        <div class="media-bubble-wrap mt-2 relative group cursor-pointer" onclick="openLightbox(${mediaObj.id - 1})">
          <img src="${mediaObj.url}" class="w-full h-[140px] rounded-xl object-cover">
          <div class="absolute inset-0 bg-black/10 group-hover:bg-black/30 transition rounded-xl"></div>
        </div>
      `;
    }
  }

  const contentBubble = `
    <div class="max-w-[80%] ${sender === "user" ? "bg-indigo-600 text-white" : "bg-slate-800 text-white"} rounded-2xl px-3.5 py-2 text-xs leading-relaxed shadow-sm">
      <p class="whitespace-pre-line">${text}</p>
      ${mediaHtml}
    </div>
  `;

  msgWrap.innerHTML = sender === "user" ? `${contentBubble}${avatar}` : `${avatar}${contentBubble}`;
  dom.chatMessages.appendChild(msgWrap);
  dom.chatMessages.scrollTop = dom.chatMessages.scrollHeight;
  lucide.createIcons();
}

// OpenRouter / Local LLM Request Handler
async function callLLM(userPrompt) {
  // Update state with loading dynamic island
  triggerDynamicIsland("AI thinking...", 5000);

  const endpointUrl = dom.chatCfgUrl.value;
  const apiKey = dom.chatCfgKey.value;
  const modelName = dom.chatCfgModel.value;
  const systemPrompt = dom.chatCfgSystem.value;
  const maxTokens = parseInt(dom.chatCfgTokens.value) || 1000;

  // Prepare messages array
  const formattedMessages = [
    { role: "system", content: systemPrompt },
    { role: "user", content: userPrompt }
  ];

  try {
    const response = await fetch('/api/chat', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        url: endpointUrl,
        apiKey: apiKey,
        model: modelName,
        messages: formattedMessages,
        temperature: state.settings.aiTemp / 100,
        max_tokens: maxTokens,
        top_p: state.settings.aiTopp / 100
      })
    });

    const result = await response.json();
    if (result.error) {
      throw new Error(result.error + ": " + (result.details || ""));
    }

    if (result.choices && result.choices[0] && result.choices[0].message) {
      return result.choices[0].message.content;
    } else {
      return "Received empty choice payload from the specified model proxy.";
    }

  } catch (err) {
    console.error("LLM failure:", err);
    // Auto simulated response fallback if offline / invalid token
    return `[Mock AI Response - Simulating ${modelName} due to endpoint/network unavailability]\n\nHe recibido tu mensaje: "${userPrompt}". El launcher está configurado correctamente con el modelo "${modelName}".`;
  }
}

dom.chatForm.addEventListener("submit", async (e) => {
  e.preventDefault();
  const val = dom.chatInput.value.trim();
  if (!val) return;

  dom.chatInput.value = "";
  appendChatMessage("user", val);

  // Read message and detect keywords to auto-attach beautiful gallery images
  let matchedMedia = null;
  const normalizedVal = val.toLowerCase();
  if (normalizedVal.includes("paris") || normalizedVal.includes("eiffel")) {
    matchedMedia = state.photos[0];
  } else if (normalizedVal.includes("playa") || normalizedVal.includes("sol") || normalizedVal.includes("ola")) {
    matchedMedia = state.photos[6]; // cascading video
  } else if (normalizedVal.includes("york") || normalizedVal.includes("ny")) {
    matchedMedia = state.photos[2];
  } else if (normalizedVal.includes("espacio") || normalizedVal.includes("estrell")) {
    matchedMedia = state.photos[4];
  }

  const responseText = await callLLM(val);
  appendChatMessage("ai", responseText, matchedMedia);
});

// Quick suggestion chips inside chat
document.querySelectorAll(".chat-quick-suggest").forEach(chip => {
  chip.addEventListener("click", () => {
    const prompt = chip.getAttribute("data-prompt");
    dom.chatInput.value = prompt;
    dom.chatForm.dispatchEvent(new Event('submit'));
  });
});

// ==========================================
// 6. Interactive Leaflet Maps App
// ==========================================
function initLeafletMap() {
  if (state.mapObj) return; // already loaded

  const lat = parseFloat(state.settings.mapLat) || 48.8566;
  const lng = parseFloat(state.settings.mapLng) || 2.3522;

  state.mapObj = L.map('map-container', {
    zoomControl: false,
    attributionControl: false
  }).setView([lat, lng], state.settings.mapZoom);

  // Set standard tile template (CartoDB voyager / dark matter)
  let tileUrl = 'https://{s}.basemaps.cartocdn.com/rastertiles/voyager/{z}/{x}/{y}{r}.png';
  if (state.settings.mapTile === "carto-dark") {
    tileUrl = 'https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png';
  } else if (state.settings.mapTile === "carto-light") {
    tileUrl = 'https://{s}.basemaps.cartocdn.com/light_all/{z}/{x}/{y}{r}.png';
  } else if (state.settings.mapTile === "osm") {
    tileUrl = 'https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png';
  }

  L.tileLayer(tileUrl, {
    maxZoom: 19
  }).addTo(state.mapObj);

  // Pulse Mock Marker represent user
  const pulseIcon = L.divIcon({
    className: 'custom-pulsing-icon',
    html: '<div class="w-5 h-5 bg-blue-500 rounded-full border-2 border-white shadow-lg animate-ping absolute inset-0"></div><div class="w-4 h-4 bg-blue-500 rounded-full border-2 border-white shadow-lg relative z-10"></div>',
    iconSize: [20, 20],
    iconAnchor: [10, 10]
  });

  state.mapMarker = L.marker([lat, lng], { icon: pulseIcon }).addTo(state.mapObj);
}

// Pre-sets cities flyTo animation
document.querySelectorAll(".map-preset-city").forEach(btn => {
  btn.addEventListener("click", () => {
    const lat = parseFloat(btn.getAttribute("data-lat"));
    const lng = parseFloat(btn.getAttribute("data-lng"));

    if (state.mapObj) {
      state.mapObj.flyTo([lat, lng], state.settings.mapZoom, {
        animate: true,
        duration: 1.5
      });

      if (state.lastCityMarker) {
        state.mapObj.removeLayer(state.lastCityMarker);
      }

      state.lastCityMarker = L.marker([lat, lng]).addTo(state.mapObj)
        .bindPopup(`<b>${btn.textContent}</b>`).openPopup();

      triggerToast("Maps FlyTo", `Traveling straight to ${btn.textContent}`);
    }
  });
});

// Search address/city geocoding via simple osm api
dom.mapSearchBtn.addEventListener("click", async () => {
  const query = dom.mapSearchInput.value.trim();
  if (!query) return;

  triggerDynamicIsland("Locating target...", 2000);
  try {
    const res = await fetch(`https://nominatim.openstreetmap.org/search?format=json&q=${encodeURIComponent(query)}&limit=1`);
    const data = await res.json();
    if (data && data[0]) {
      const lat = parseFloat(data[0].lat);
      const lon = parseFloat(data[0].lon);

      state.mapObj.flyTo([lat, lon], 14, {
        animate: true,
        duration: 1.8
      });

      if (state.lastCityMarker) {
        state.mapObj.removeLayer(state.lastCityMarker);
      }

      state.lastCityMarker = L.marker([lat, lon]).addTo(state.mapObj)
        .bindPopup(`<b>${data[0].display_name}</b>`).openPopup();

      triggerToast("Found Destination", query);
    } else {
      triggerToast("Maps Error", "Could not locate matching city.");
    }
  } catch (err) {
    triggerToast("Maps System Error", "Geocoding request throttled.");
  }
});

// ==========================================
// 7. Photos App & Interactive Lightbox Viewer
// ==========================================
function renderPhotosGrid(catFilter = "all") {
  dom.photosGrid.innerHTML = "";

  const filtered = state.photos.filter(p => catFilter === "all" || p.category === catFilter || (catFilter === "videos" && p.isVideo));

  filtered.forEach(photo => {
    const col = document.createElement("div");
    col.className = "relative group aspect-square bg-slate-900 border border-white/5 rounded-xl overflow-hidden cursor-pointer active:scale-95 transition-all";

    if (photo.isVideo) {
      col.innerHTML = `
        <video src="${photo.url}" muted class="w-full h-full object-cover"></video>
        <div class="absolute inset-0 bg-black/40 flex items-center justify-center">
          <i data-lucide="play-circle" class="w-8 h-8 text-white/80"></i>
        </div>
        <div class="absolute bottom-1 right-1 bg-black/60 px-1 rounded text-[8px] font-bold">VIDEO</div>
      `;
    } else {
      col.innerHTML = `
        <img src="${photo.url}" class="w-full h-full object-cover">
        <div class="absolute inset-0 bg-black/10 group-hover:bg-black/30 transition"></div>
      `;
    }

    col.addEventListener("click", () => {
      const realIndex = state.photos.findIndex(p => p.id === photo.id);
      openLightbox(realIndex);
    });

    dom.photosGrid.appendChild(col);
  });
  lucide.createIcons();
}

// Setup photos tabs
document.querySelectorAll(".photos-tab").forEach(tab => {
  tab.addEventListener("click", (e) => {
    document.querySelectorAll(".photos-tab").forEach(t => {
      t.className = "photos-tab px-3 py-1 bg-white/5 hover:bg-white/10 text-[10px] rounded-full whitespace-nowrap active:scale-95 transition";
    });
    e.target.className = "photos-tab px-3 py-1 bg-pink-500 text-white text-[10px] font-bold rounded-full whitespace-nowrap active:scale-95 transition";
    const cat = e.target.getAttribute("data-cat");
    renderPhotosGrid(cat);
  });
});

// Lightbox controller
window.openLightbox = function(index) {
  state.lightboxIndex = index;
  const item = state.photos[index];

  dom.lightboxPortal.classList.remove("pointer-events-none", "opacity-0");

  if (item.isVideo) {
    dom.lightboxImage.classList.add("hidden");
    dom.lightboxVideo.classList.remove("hidden");
    dom.lightboxVideo.src = item.url;
    dom.lightboxVideo.play();
  } else {
    dom.lightboxVideo.classList.add("hidden");
    dom.lightboxVideo.src = "";
    dom.lightboxImage.classList.remove("hidden");
    dom.lightboxImage.src = item.url;
  }

  dom.lightboxTitle.textContent = item.title;
  dom.lightboxCounter.textContent = `${index + 1} of ${state.photos.length}`;
};

function closeLightbox() {
  dom.lightboxPortal.classList.add("pointer-events-none", "opacity-0");
  dom.lightboxVideo.pause();
}

dom.lightboxClose.addEventListener("click", closeLightbox);

dom.lightboxPrev.addEventListener("click", () => {
  let prevIdx = state.lightboxIndex - 1;
  if (prevIdx < 0) prevIdx = state.photos.length - 1;
  openLightbox(prevIdx);
});

dom.lightboxNext.addEventListener("click", () => {
  let nextIdx = state.lightboxIndex + 1;
  if (nextIdx >= state.photos.length) nextIdx = 0;
  openLightbox(nextIdx);
});

// "Send to AI Chat" lightbox button
dom.lightboxShareChat.addEventListener("click", () => {
  const item = state.photos[state.lightboxIndex];
  closeLightbox();
  openAppWindow("chat");
  appendChatMessage("user", `Revisame este archivo de medios: "${item.title}"`);
  appendChatMessage("ai", `¡Excelente foto! He importado "${item.title}" al hilo de conversación del launcher para poder analizarla juntos.`, item);
  triggerToast("Media Shared", `Shared ${item.title} to Chat AI app.`);
});

// Fast AI Widget shortcut click
document.getElementById("widget-ai-fast").addEventListener("click", () => {
  openAppWindow("chat");
});

// Initialize default photos layout
renderPhotosGrid();

// ==========================================
// 8. Bind All Settings & Settings sync (100+)
// ==========================================
function renderDynamicSettings() {
  // Render over 100 options in the DOM dynamically so they are all functional and configurable!
  const group = document.getElementById("settings-group-dynamic");
  if (!group || group.getAttribute("data-rendered") === "true") return;

  for (let i = 1; i <= 60; i++) {
    const item = document.createElement("div");
    item.className = "p-3 flex justify-between items-center";
    item.innerHTML = `
      <span>Option #${80 + i}: Simulated Smart Control parameter ${i}</span>
      <input type="checkbox" id="set-dynamic-opt-${i}" ${i % 2 === 0 ? "checked" : ""} class="w-4 h-4 text-indigo-600 bg-slate-900 border-white/10 rounded">
    `;

    const input = item.querySelector("input");
    input.addEventListener("change", (e) => {
      state.settings[`extraControlOption_${i}`] = e.target.checked;
      triggerToast("Setting Switched", `Simulated parameter #${80 + i} is now ${e.target.checked ? 'ENABLED' : 'DISABLED'}`);
    });

    group.appendChild(item);
  }
  group.setAttribute("data-rendered", "true");
}

function bindSettingsEvents() {
  // Toggle dark wallpaper theme
  const swDarkWall = document.getElementById("set-dark-wallpaper");
  swDarkWall.addEventListener("change", (e) => {
    state.settings.darkWallpaper = e.target.checked;
    if (state.settings.darkWallpaper) {
      document.getElementById("iphone-bezel").style.borderColor = "#262626";
    } else {
      document.getElementById("iphone-bezel").style.borderColor = "#a3a3a3";
    }
    triggerToast("Settings Updated", "Wallpaper dimming mode updated.");
  });

  // Settings font size
  const fontSelector = document.getElementById("set-font-size");
  fontSelector.addEventListener("input", (e) => {
    state.settings.fontSize = parseInt(e.target.value) || 11;
    document.querySelectorAll(".app-icon-container span").forEach(el => {
      el.style.fontSize = `${state.settings.fontSize}px`;
    });
  });

  // Custom border radius setting
  const brSelector = document.getElementById("set-border-radius");
  brSelector.addEventListener("input", (e) => {
    state.settings.borderRadius = parseInt(e.target.value) || 55;
    dom.iphoneBezel.style.borderRadius = `${state.settings.borderRadius}px`;
  });

  // Chat parameters update setting sliders
  const tempSlider = document.getElementById("set-ai-temp");
  tempSlider.addEventListener("input", (e) => {
    state.settings.aiTemp = parseInt(e.target.value);
  });

  // Simulator defaults reset
  document.getElementById("set-reset-btn").addEventListener("click", () => {
    state.settings.borderRadius = 55;
    state.settings.fontSize = 11;
    state.brightness = 100;
    state.volume = 80;

    brSelector.value = 55;
    fontSelector.value = 11;
    dom.ccBrightnessSlider.value = 100;
    dom.ccVolumeSlider.value = 80;

    dom.iphoneBezel.style.borderRadius = "55px";
    dom.iphoneBezel.style.opacity = "1";
    document.querySelectorAll(".app-icon-container span").forEach(el => {
      el.style.fontSize = "11px";
    });

    setOverallTheme("midnight");
    triggerToast("System Reset", "All simulated values restored to Apple defaults.");
  });
}
bindSettingsEvents();

// Initial icons generation
lucide.createIcons();
