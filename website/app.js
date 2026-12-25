const PLATFORMS = [
  { id: "amazon", name: "Amazon", color: "#ff9900", rate: 3.0, url: (q, t) => `https://www.amazon.com/s?k=${encodeURIComponent(q)}${t ? `&tag=${encodeURIComponent(t)}` : ""}` },
  { id: "bestbuy", name: "Best Buy", color: "#0046be", rate: 1.5, url: (q, t) => `https://www.bestbuy.com/site/searchpage.jsp?st=${encodeURIComponent(q)}${t ? `&ref=${encodeURIComponent(t)}` : ""}` },
  { id: "walmart", name: "Walmart", color: "#0071ce", rate: 4.0, url: (q, t) => `https://www.walmart.com/search?q=${encodeURIComponent(q)}${t ? `&athcpid=${encodeURIComponent(t)}` : ""}` },
  { id: "target", name: "Target", color: "#cc0000", rate: 3.5, url: (q) => `https://www.target.com/s?searchTerm=${encodeURIComponent(q)}` },
  { id: "ebay", name: "eBay", color: "#e53238", rate: 2.5, url: (q, t) => `https://www.ebay.com/sch/i.html?_nkw=${encodeURIComponent(q)}${t ? `&campid=${encodeURIComponent(t)}` : ""}` },
  { id: "newegg", name: "Newegg", color: "#f26c21", rate: 2.0, url: (q) => `https://www.newegg.com/p/pl?d=${encodeURIComponent(q)}` },
  { id: "gshopping", name: "Google Shopping", color: "#059669", rate: 0.0, url: (q) => `https://www.google.com/search?tbm=shop&q=${encodeURIComponent(q)}` },
];

const CATEGORIES = ["All", "Audio", "Laptops", "Phones", "Gaming", "Home", "Wearables"];
const TRENDING = ["Sony WH-1000XM5", "AirPods Pro 2", "iPad Air M2", "Dyson V15", "PS5 Slim"];

const CATALOG = [
  { id: "sony_wh1000xm5", title: "Sony WH-1000XM5 Wireless", category: "Audio", subtitle: "Active noise canceling · 30 hr battery", msrp: 39999, sponsored: false, history: [39999, 37800, 34800, 35900, 32900, 30500, 29400],
    offers: [{ storeId: "walmart", store: "Walmart", price: 29400, ship: 0, rate: 4.0 }, { storeId: "amazon", store: "Amazon", price: 29800, ship: 0, rate: 3.0 }, { storeId: "ebay", store: "eBay", price: 28999, ship: 999, rate: 2.5 }, { storeId: "bestbuy", store: "Best Buy", price: 32999, ship: 0, rate: 1.5 }] },
  { id: "airpods_pro_2", title: "Apple AirPods Pro (2nd Gen)", category: "Audio", subtitle: "USB-C MagSafe case · H2 chip", msrp: 24900, sponsored: false, history: [24900, 22900, 19999, 21900, 19900, 19499, 18999],
    offers: [{ storeId: "amazon", store: "Amazon", price: 18999, ship: 0, rate: 3.0 }, { storeId: "walmart", store: "Walmart", price: 19900, ship: 0, rate: 4.0 }, { storeId: "target", store: "Target", price: 19999, ship: 0, rate: 3.5 }, { storeId: "bestbuy", store: "Best Buy", price: 20999, ship: 0, rate: 1.5 }] },
  { id: "macbook_air_m3", title: 'MacBook Air 13" M3 (16GB)', category: "Laptops", subtitle: "256GB SSD · Liquid Retina · 18 hr battery", msrp: 109900, sponsored: true, history: [109900, 104900, 99900, 97900, 94900, 92900, 89900],
    offers: [{ storeId: "bestbuy", store: "Best Buy", price: 89900, ship: 0, rate: 1.5 }, { storeId: "amazon", store: "Amazon", price: 92900, ship: 0, rate: 3.0 }, { storeId: "walmart", store: "Walmart", price: 94900, ship: 0, rate: 4.0 }] },
  { id: "pixel_9_pro", title: "Google Pixel 9 Pro 128GB", category: "Phones", subtitle: "Unlocked · 6.3\" OLED · Triple camera", msrp: 99900, sponsored: false, history: [99900, 94900, 89900, 89900, 84900, 82900, 79900],
    offers: [{ storeId: "amazon", store: "Amazon", price: 79900, ship: 0, rate: 3.0 }, { storeId: "bestbuy", store: "Best Buy", price: 84900, ship: 0, rate: 1.5 }, { storeId: "target", store: "Target", price: 87900, ship: 0, rate: 3.5 }] },
  { id: "ps5_slim", title: "PlayStation 5 Slim Digital", category: "Gaming", subtitle: "1TB NVMe SSD · 4K 120Hz", msrp: 44999, sponsored: false, history: [44999, 44999, 42499, 39999, 39999, 38499, 37400],
    offers: [{ storeId: "walmart", store: "Walmart", price: 37400, ship: 0, rate: 4.0 }, { storeId: "amazon", store: "Amazon", price: 37999, ship: 0, rate: 3.0 }, { storeId: "bestbuy", store: "Best Buy", price: 39999, ship: 0, rate: 1.5 }] },
  { id: "dyson_v15", title: "Dyson V15 Detect Cordless", category: "Home", subtitle: "Fluffy Optic laser · 60 min runtime", msrp: 74999, sponsored: false, history: [74999, 69999, 64999, 64999, 59999, 58900, 56999],
    offers: [{ storeId: "target", store: "Target", price: 56999, ship: 0, rate: 3.5 }, { storeId: "amazon", store: "Amazon", price: 59900, ship: 0, rate: 3.0 }, { storeId: "walmart", store: "Walmart", price: 59999, ship: 0, rate: 4.0 }] },
];

const state = {
  query: "Sony WH-1000XM5",
  category: "All",
  sort: "drop",
  cycle: "annual",
  tags: JSON.parse(localStorage.getItem("ps_tags") || '{"amazon":"pricescout-20","bestbuy":"","walmart":"","ebay":""}'),
  showSponsored: JSON.parse(localStorage.getItem("ps_sponsored") ?? "true"),
  waitlist: JSON.parse(localStorage.getItem("ps_waitlist") || "false"),
  watchlist: JSON.parse(localStorage.getItem("ps_watchlist") || "[]"),
  comparisons: JSON.parse(localStorage.getItem("ps_comparisons") || "[]"),
  clicks: JSON.parse(localStorage.getItem("ps_clicks") || "[]"),
  draftOffers: [
    { store: "Amazon", price: "", ship: "0" },
    { store: "Best Buy", price: "", ship: "0" },
    { store: "Walmart", price: "", ship: "0" },
  ],
};

const fmt = (cents) => `$${(cents / 100).toLocaleString("en-US", { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`;
const lowestOf = (p) => [...p.offers].sort((a, b) => (a.price + a.ship) - (b.price + b.ship))[0];

function saveState() {
  localStorage.setItem("ps_tags", JSON.stringify(state.tags));
  localStorage.setItem("ps_sponsored", JSON.stringify(state.showSponsored));
  localStorage.setItem("ps_waitlist", JSON.stringify(state.waitlist));
  localStorage.setItem("ps_watchlist", JSON.stringify(state.watchlist));
  localStorage.setItem("ps_comparisons", JSON.stringify(state.comparisons));
  localStorage.setItem("ps_clicks", JSON.stringify(state.clicks));
}

function recordClick(title, store, priceCents, rate) {
  const est = Math.round(priceCents * (rate / 100));
  state.clicks.unshift({ title, store, priceCents, rate, est, ts: Date.now() });
  saveState();
  renderRevenue();
}

function renderPlatforms() {
  document.getElementById("activeQueryLabel").textContent = `"${state.query}"`;
  const grid = document.getElementById("platformGrid");
  grid.innerHTML = PLATFORMS.map((p) => {
    const tag = state.tags[p.id] || "";
    const href = p.url(state.query, tag);
    return `
      <a class="platform-tile" href="${href}" target="_blank" rel="noopener noreferrer" data-store="${p.name}" data-rate="${p.rate}">
        <span class="left">
          <span class="dot" style="background:${p.color}"></span>
          <span><strong>${p.name}</strong><small>${p.rate > 0 ? `${p.rate}% partner` : "Meta-search"}</small></span>
        </span>
        <span aria-hidden="true">↗</span>
      </a>`;
  }).join("");
  grid.querySelectorAll(".platform-tile").forEach((el) => {
    el.addEventListener("click", () => recordClick(state.query, el.dataset.store, 0, Number(el.dataset.rate)));
  });
}

function renderTrending() {
  const row = document.getElementById("trendingChips");
  row.innerHTML = TRENDING.map((q) => `<button type="button" class="chip">${q}</button>`).join("");
  row.querySelectorAll("button").forEach((btn) => {
    btn.addEventListener("click", () => {
      state.query = btn.textContent;
      document.getElementById("searchInput").value = state.query;
      renderPlatforms();
    });
  });
}

function renderOfferRows() {
  const box = document.getElementById("offerRows");
  box.innerHTML = state.draftOffers.map((o, idx) => `
    <div class="offer-row">
      <input class="input" data-idx="${idx}" data-field="store" value="${o.store}" placeholder="Store" />
      <input class="input" data-idx="${idx}" data-field="price" value="${o.price}" type="number" step="0.01" placeholder="Price ($)" />
      <input class="input" data-idx="${idx}" data-field="ship" value="${o.ship}" type="number" step="0.01" placeholder="Ship ($)" />
      ${state.draftOffers.length > 2 ? `<button type="button" class="btn btn-outline btn-sm" data-rm="${idx}">Remove</button>` : `<span></span>`}
    </div>`).join("");
  box.querySelectorAll("input").forEach((inp) => {
    inp.addEventListener("input", () => {
      state.draftOffers[Number(inp.dataset.idx)][inp.dataset.field] = inp.value;
      updateLiveWinner();
    });
  });
  box.querySelectorAll("[data-rm]").forEach((btn) => {
    btn.addEventListener("click", () => {
      state.draftOffers.splice(Number(btn.dataset.rm), 1);
      renderOfferRows();
      updateLiveWinner();
    });
  });
}

function getParsedDrafts() {
  return state.draftOffers
    .map((o) => ({ store: o.store.trim(), cents: Math.round((parseFloat(o.price) + (parseFloat(o.ship) || 0)) * 100) }))
    .filter((o) => o.store && Number.isFinite(o.cents) && o.cents >= 0 && o.price !== "")
    .filter(() => true);
}

function updateLiveWinner() {
  const parsed = state.draftOffers
    .filter((o) => o.store.trim() && o.price !== "" && !Number.isNaN(parseFloat(o.price)))
    .map((o) => ({ store: o.store.trim(), cents: Math.round((parseFloat(o.price) + (parseFloat(o.ship) || 0)) * 100) }))
    .sort((a, b) => a.cents - b.cents);
  const el = document.getElementById("liveWinnerPreview");
  if (!parsed.length) {
    el.textContent = "Enter at least one store price to see the winner.";
    return;
  }
  const low = parsed[0];
  const high = parsed[parsed.length - 1];
  const diff = high.cents - low.cents;
  el.textContent = diff > 0
    ? `Lowest: ${low.store} at ${fmt(low.cents)} — saves ${fmt(diff)} vs ${high.store}`
    : `Lowest: ${low.store} at ${fmt(low.cents)}`;
}

function renderSavedComparisons() {
  const box = document.getElementById("savedComparisonsList");
  box.innerHTML = state.comparisons.map((c, idx) => `
    <div class="card">
      <div class="badge-row">
        <span class="badge-lowest">Lowest · ${c.lowestStore}</span>
        <button type="button" class="btn btn-outline btn-sm" data-del-comp="${idx}">Delete</button>
      </div>
      <h3 style="margin:8px 0 4px">${c.name}</h3>
      <div class="price-row">
        <span class="price-big">${fmt(c.lowCents)}</span>
        <span class="mono-subtle">Saves ${fmt(c.highCents - c.lowCents)}</span>
      </div>
    </div>`).join("");
  box.querySelectorAll("[data-del-comp]").forEach((btn) => {
    btn.addEventListener("click", () => {
      state.comparisons.splice(Number(btn.dataset.delComp), 1);
      saveState();
      renderSavedComparisons();
    });
  });
}

function renderCatalog() {
  const chipBox = document.getElementById("categoryChips");
  chipBox.innerHTML = CATEGORIES.map((c) => `<button type="button" class="chip ${c === state.category ? "active" : ""}" data-cat="${c}">${c}</button>`).join("");
  chipBox.querySelectorAll("button").forEach((b) => b.addEventListener("click", () => { state.category = b.dataset.cat; renderCatalog(); }));

  let list = CATALOG.filter((p) => (state.category === "All" || p.category === state.category) && (state.showSponsored || !p.sponsored));
  if (state.sort === "low") list.sort((a, b) => (lowestOf(a).price + lowestOf(a).ship) - (lowestOf(b).price + lowestOf(b).ship));
  else if (state.sort === "spread") list.sort((a, b) => (Math.max(...b.offers.map((o) => o.price + o.ship)) - (lowestOf(b).price + lowestOf(b).ship)) - (Math.max(...a.offers.map((o) => o.price + o.ship)) - (lowestOf(a).price + lowestOf(a).ship)));
  else list.sort((a, b) => ((b.msrp - (lowestOf(b).price + lowestOf(b).ship)) / b.msrp) - ((a.msrp - (lowestOf(a).price + lowestOf(a).ship)) / a.msrp));

  const grid = document.getElementById("catalogGrid");
  grid.innerHTML = list.map((p) => {
    const low = lowestOf(p);
    const landed = low.price + low.ship;
    const drop = Math.round(((p.msrp - landed) / p.msrp) * 100);
    return `
      <article class="card product-card ${p.sponsored ? "sponsored" : ""}" data-id="${p.id}">
        <div class="badge-row">
          <div>
            <span class="badge-lowest">Lowest</span>
            ${p.sponsored ? `<span class="badge-sponsored">Sponsored</span>` : ""}
          </div>
          <span class="badge-drop">-${drop}%</span>
        </div>
        <div>
          <h3 style="margin:0 0 2px">${p.title}</h3>
          <small class="muted" style="margin:0">${p.subtitle}</small>
        </div>
        <div class="price-row">
          <div><span class="price-big">${fmt(landed)}</span><span class="msrp">${fmt(p.msrp)}</span></div>
          <span class="mono-subtle">${low.store}</span>
        </div>
      </article>`;
  }).join("");
  grid.querySelectorAll(".product-card").forEach((el) => {
    el.addEventListener("click", () => openModal(CATALOG.find((x) => x.id === el.dataset.id)));
  });
}

function buildSparklineSvg(points) {
  const w = 520, h = 110, min = Math.min(...points) * 0.96, max = Math.max(...points) * 1.03;
  const span = Math.max(1, max - min);
  const coords = points.map((v, i) => `${(i / (points.length - 1)) * w},${h - ((v - min) / span) * h}`).join(" ");
  return `<svg viewBox="0 0 ${w} ${h}" style="width:100%;height:110px;display:block;margin:8px 0">
    <polyline fill="none" stroke="#059669" stroke-width="3" stroke-linecap="round" stroke-linejoin="round" points="${coords}" />
  </svg>`;
}

function openModal(product) {
  const modal = document.getElementById("productModal");
  const sorted = [...product.offers].sort((a, b) => (a.price + a.ship) - (b.price + b.ship));
  const best = sorted[0];
  document.getElementById("productModalBody").innerHTML = `
    <div style="display:flex;justify-content:space-between;align-items:flex-start;gap:12px">
      <div>
        <span class="badge-lowest">${product.category}</span>
        ${product.sponsored ? `<span class="badge-sponsored">Sponsored</span>` : ""}
        <h2 style="margin:8px 0 4px">${product.title}</h2>
        <p class="muted">${product.subtitle}</p>
      </div>
      <button type="button" class="btn btn-outline btn-sm" id="closeModalBtn">Close</button>
    </div>
    ${buildSparklineSvg(product.history)}
    <div style="margin:12px 0">
      ${sorted.map((o, i) => {
        const plat = PLATFORMS.find((x) => x.id === o.storeId);
        const href = plat ? plat.url(product.title, state.tags[o.storeId] || "") : "#";
        return `<div class="modal-offer ${i === 0 ? "best" : ""}">
          <div><strong>${o.store}</strong>${i === 0 ? " · <small class='emerald'>BEST</small>" : ""}<br/><small class="muted">${o.ship === 0 ? "Free shipping" : `+${fmt(o.ship)} ship`} · ${o.rate}% partner</small></div>
          <div style="display:flex;align-items:center;gap:10px">
            <span class="mono" style="font-weight:700">${fmt(o.price + o.ship)}</span>
            <a class="btn btn-primary btn-sm" href="${href}" target="_blank" rel="noopener noreferrer" data-buy="${o.store}" data-price="${o.price + o.ship}" data-rate="${o.rate}">Go ↗</a>
          </div>
        </div>`;
      }).join("")}
    </div>
    <button type="button" class="btn btn-emerald" id="modalWatchBtn">Track ${product.title} in Watchlist</button>
  `;
  modal.querySelector("#closeModalBtn").onclick = () => modal.close();
  modal.querySelector("#modalWatchBtn").onclick = () => {
    if (!state.watchlist.some((w) => w.id === product.id)) {
      state.watchlist.push({ id: product.id, title: product.title, store: best.store, current: best.price + best.ship, target: Math.round((best.price + best.ship) * 0.92), msrp: product.msrp });
      saveState();
      renderWatchlist();
    }
    modal.close();
  };
  modal.querySelectorAll("[data-buy]").forEach((a) => {
    a.addEventListener("click", () => recordClick(product.title, a.dataset.buy, Number(a.dataset.price), Number(a.dataset.rate)));
  });
  modal.showModal();
}

function renderWatchlist() {
  const grid = document.getElementById("watchlistGrid");
  document.getElementById("navWatchCount").textContent = state.watchlist.length;
  document.getElementById("kpiCount").textContent = state.watchlist.length;
  const totalSavings = state.watchlist.reduce((acc, w) => acc + Math.max(0, w.msrp - w.current), 0);
  document.getElementById("kpiSavings").textContent = fmt(totalSavings);
  if (!state.watchlist.length) {
    grid.innerHTML = `<div class="card" style="grid-column:1/-1;text-align:center;padding:34px"><h3>No tracked items yet</h3><p class="muted">Click any product in the Reference Deal Catalog above to track its target price.</p></div>`;
    return;
  }
  grid.innerHTML = state.watchlist.map((w, idx) => `
    <div class="card">
      <div class="badge-row">
        <span class="badge-lowest">${w.store}</span>
        <button type="button" class="btn btn-outline btn-sm" data-rm-watch="${idx}">Remove</button>
      </div>
      <h3 style="margin:8px 0 4px">${w.title}</h3>
      <div class="price-row">
        <div><span class="price-big">${fmt(w.current)}</span></div>
        <span class="mono-subtle">Target ${fmt(w.target)}</span>
      </div>
    </div>`).join("");
  grid.querySelectorAll("[data-rm-watch]").forEach((b) => {
    b.addEventListener("click", () => { state.watchlist.splice(Number(b.dataset.rmWatch), 1); saveState(); renderWatchlist(); });
  });
}

function renderRevenue() {
  const totalEst = state.clicks.reduce((s, c) => s + c.est, 0);
  document.getElementById("revCommission").textContent = fmt(totalEst);
  document.getElementById("revClicks").textContent = state.clicks.length;
  const counts = {};
  state.clicks.forEach((c) => { counts[c.store] = (counts[c.store] || 0) + 1; });
  const entries = Object.entries(counts).sort((a, b) => b[1] - a[1]);
  const max = entries[0]?.[1] || 1;
  document.getElementById("storeBars").innerHTML = entries.length
    ? entries.map(([store, n]) => `<div class="bar-row"><span>${store}</span><div class="bar-track"><div class="bar-fill" style="width:${(n / max) * 100}%"></div></div><span class="mono">${n}</span></div>`).join("")
    : `<p class="muted">Click any store link above to record live partner click analytics.</p>`;
}

function syncMonetizeControls() {
  document.getElementById("tagAmazon").value = state.tags.amazon || "";
  document.getElementById("tagBestBuy").value = state.tags.bestbuy || "";
  document.getElementById("tagWalmart").value = state.tags.walmart || "";
  document.getElementById("tagEbay").value = state.tags.ebay || "";
  document.getElementById("toggleSponsored").checked = state.showSponsored;
  document.getElementById("waitlistStatus").textContent = state.waitlist ? "You're on the PriceScout Pro launch waitlist!" : "No charge today. Early access invitation.";
  document.getElementById("joinWaitlistBtn").textContent = state.waitlist ? "On Waitlist (Leave)" : "Join Pro Launch Waitlist";
}

document.getElementById("searchForm").addEventListener("submit", (e) => {
  e.preventDefault();
  const q = document.getElementById("searchInput").value.trim();
  if (q) state.query = q;
  renderPlatforms();
});
document.getElementById("addOfferRowBtn").addEventListener("click", () => {
  if (state.draftOffers.length < 6) { state.draftOffers.push({ store: "Target", price: "", ship: "0" }); renderOfferRows(); }
});
document.getElementById("saveComparisonBtn").addEventListener("click", () => {
  const name = document.getElementById("customName").value.trim();
  const parsed = state.draftOffers
    .filter((o) => o.store.trim() && o.price !== "" && !Number.isNaN(parseFloat(o.price)))
    .map((o) => ({ store: o.store.trim(), cents: Math.round((parseFloat(o.price) + (parseFloat(o.ship) || 0)) * 100) }))
    .sort((a, b) => a.cents - b.cents);
  if (!name || !parsed.length) return;
  state.comparisons.unshift({ name, lowestStore: parsed[0].store, lowCents: parsed[0].cents, highCents: parsed[parsed.length - 1].cents });
  document.getElementById("customName").value = "";
  saveState();
  renderSavedComparisons();
});
document.getElementById("sortSelect").addEventListener("change", (e) => { state.sort = e.target.value; renderCatalog(); });
document.getElementById("tagsForm").addEventListener("submit", (e) => {
  e.preventDefault();
  state.tags = {
    amazon: document.getElementById("tagAmazon").value.trim(),
    bestbuy: document.getElementById("tagBestBuy").value.trim(),
    walmart: document.getElementById("tagWalmart").value.trim(),
    ebay: document.getElementById("tagEbay").value.trim(),
  };
  state.showSponsored = document.getElementById("toggleSponsored").checked;
  saveState();
  renderPlatforms();
  renderCatalog();
});
document.querySelectorAll(".toggle-btn").forEach((btn) => {
  btn.addEventListener("click", () => {
    document.querySelectorAll(".toggle-btn").forEach((b) => b.classList.remove("active"));
    btn.classList.add("active");
    state.cycle = btn.dataset.cycle;
    document.getElementById("proPriceDisplay").innerHTML = state.cycle === "annual" ? `$3.33<span>/mo</span>` : `$4.99<span>/mo</span>`;
  });
});
document.getElementById("joinWaitlistBtn").addEventListener("click", () => {
  state.waitlist = !state.waitlist;
  saveState();
  syncMonetizeControls();
});

renderTrending();
renderPlatforms();
renderOfferRows();
updateLiveWinner();
renderSavedComparisons();
renderCatalog();
renderWatchlist();
renderRevenue();
syncMonetizeControls();
