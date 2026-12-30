/**
 * Safe DOM helpers for JAHID AI STUDIO Admin Panel.
 * Avoids innerHTML interpolation of user/database content to prevent XSS.
 */

export function el(tag, attrs = {}, children = []) {
  const node = document.createElement(tag);
  for (const [key, value] of Object.entries(attrs || {})) {
    if (value === null || value === undefined || value === false) continue;
    if (key === "class") {
      node.className = String(value);
    } else if (key === "text") {
      node.textContent = String(value);
    } else if (key.startsWith("on") && typeof value === "function") {
      node.addEventListener(key.slice(2).toLowerCase(), value);
    } else if (key === "dataset" && typeof value === "object") {
      for (const [dk, dv] of Object.entries(value)) {
        node.dataset[dk] = String(dv);
      }
    } else if (value === true) {
      node.setAttribute(key, "");
    } else {
      node.setAttribute(key, String(value));
    }
  }
  const list = Array.isArray(children) ? children : [children];
  for (const child of list) {
    if (child === null || child === undefined || child === false) continue;
    if (typeof child === "string" || typeof child === "number") {
      node.appendChild(document.createTextNode(String(child)));
    } else {
      node.appendChild(child);
    }
  }
  return node;
}

export function clear(node) {
  while (node.firstChild) node.removeChild(node.firstChild);
}

export function isSafeHttpUrl(url) {
  if (!url) return true;
  const trimmed = String(url).trim();
  if (!trimmed) return true;
  try {
    const parsed = new URL(trimmed);
    return parsed.protocol === "https:" || parsed.protocol === "http:";
  } catch {
    return false;
  }
}

export function requireSafeUrlOrEmpty(raw, label) {
  const trimmed = String(raw || "").trim();
  if (!trimmed) return "";
  if (!isSafeHttpUrl(trimmed)) {
    throw new Error(`${label} must start with https:// or http://`);
  }
  return trimmed;
}

export function slugifyId(input, prefix = "item") {
  const clean = String(input || "")
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, "_")
    .replace(/^_+|_+$/g, "")
    .slice(0, 48);
  const rand = Math.random().toString(36).slice(2, 7);
  return `${clean || prefix}_${rand}`;
}

export function formatTimestamp(ts) {
  if (!ts) return "Just now";
  const date = typeof ts.toDate === "function" ? ts.toDate() : new Date(ts);
  if (Number.isNaN(date.getTime())) return "—";
  return date.toLocaleString(undefined, {
    month: "short",
    day: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  });
}

export function showToast(message, type = "info") {
  const host = document.getElementById("toast-host");
  if (!host) return;
  const node = el("div", { class: `toast toast-${type}`, text: message });
  host.appendChild(node);
  requestAnimationFrame(() => node.classList.add("show"));
  setTimeout(() => {
    node.classList.remove("show");
    setTimeout(() => node.remove(), 260);
  }, 3400);
}

export function openModal({ title, body, actions = [] }) {
  const root = document.getElementById("modal-root");
  if (!root) return () => {};
  clear(root);

  const close = () => {
    root.classList.remove("open");
    clear(root);
  };

  const backdrop = el("div", {
    class: "modal-backdrop",
    onClick: (e) => {
      if (e.target === backdrop) close();
    },
  });

  const dialog = el("div", { class: "modal-card", role: "dialog", "aria-modal": "true" }, [
    el("div", { class: "modal-header" }, [
      el("h3", { text: title }),
      el("button", {
        type: "button",
        class: "icon-btn",
        "aria-label": "Close modal",
        text: "×",
        onClick: close,
      }),
    ]),
    el("div", { class: "modal-body" }, [body]),
    actions.length
      ? el("div", { class: "modal-footer" }, actions.map((a) => (typeof a === "function" ? a(close) : a)))
      : null,
  ]);

  backdrop.appendChild(dialog);
  root.appendChild(backdrop);
  requestAnimationFrame(() => root.classList.add("open"));
  return close;
}

export function createSvgIcon(pathD, size = 18) {
  const ns = "http://www.w3.org/2000/svg";
  const svg = document.createElementNS(ns, "svg");
  svg.setAttribute("width", String(size));
  svg.setAttribute("height", String(size));
  svg.setAttribute("viewBox", "0 0 24 24");
  svg.setAttribute("fill", "none");
  svg.setAttribute("stroke", "currentColor");
  svg.setAttribute("stroke-width", "1.9");
  svg.setAttribute("stroke-linecap", "round");
  svg.setAttribute("stroke-linejoin", "round");
  const path = document.createElementNS(ns, "path");
  path.setAttribute("d", pathD);
  svg.appendChild(path);
  return svg;
}

export function buildBarChartSvg(series) {
  const ns = "http://www.w3.org/2000/svg";
  const width = 520;
  const height = 210;
  const padL = 36;
  const padR = 16;
  const padT = 18;
  const padB = 34;
  const plotW = width - padL - padR;
  const plotH = height - padT - padB;
  const maxVal = Math.max(1, ...series.map((s) => s.value));

  const svg = document.createElementNS(ns, "svg");
  svg.setAttribute("viewBox", `0 0 ${width} ${height}`);
  svg.setAttribute("class", "chart-svg");

  // Defs gradient
  const defs = document.createElementNS(ns, "defs");
  const grad = document.createElementNS(ns, "linearGradient");
  grad.setAttribute("id", "barGradPurpleBlue");
  grad.setAttribute("x1", "0");
  grad.setAttribute("y1", "0");
  grad.setAttribute("x2", "0");
  grad.setAttribute("y2", "1");
  const s1 = document.createElementNS(ns, "stop");
  s1.setAttribute("offset", "0%");
  s1.setAttribute("stop-color", "#A78BFA");
  const s2 = document.createElementNS(ns, "stop");
  s2.setAttribute("offset", "100%");
  s2.setAttribute("stop-color", "#4F46E5");
  grad.append(s1, s2);
  defs.appendChild(grad);
  svg.appendChild(defs);

  // Horizontal grid lines
  for (let i = 0; i <= 4; i++) {
    const y = padT + (plotH * i) / 4;
    const line = document.createElementNS(ns, "line");
    line.setAttribute("x1", String(padL));
    line.setAttribute("x2", String(width - padR));
    line.setAttribute("y1", String(y));
    line.setAttribute("y2", String(y));
    line.setAttribute("stroke", "rgba(148,163,184,0.16)");
    line.setAttribute("stroke-dasharray", i === 4 ? "" : "4 4");
    svg.appendChild(line);

    const tick = document.createElementNS(ns, "text");
    tick.setAttribute("x", String(padL - 8));
    tick.setAttribute("y", String(y + 4));
    tick.setAttribute("text-anchor", "end");
    tick.setAttribute("fill", "#94A3B8");
    tick.setAttribute("font-size", "11");
    tick.textContent = String(Math.round((maxVal * (4 - i)) / 4));
    svg.appendChild(tick);
  }

  const slot = plotW / Math.max(1, series.length);
  const barW = Math.min(48, slot * 0.56);

  series.forEach((item, idx) => {
    const cx = padL + slot * idx + slot / 2;
    const barH = Math.max(4, (item.value / maxVal) * plotH);
    const y = padT + plotH - barH;

    const rect = document.createElementNS(ns, "rect");
    rect.setAttribute("x", String(cx - barW / 2));
    rect.setAttribute("y", String(y));
    rect.setAttribute("width", String(barW));
    rect.setAttribute("height", String(barH));
    rect.setAttribute("rx", "8");
    rect.setAttribute("fill", item.color || "url(#barGradPurpleBlue)");
    svg.appendChild(rect);

    const val = document.createElementNS(ns, "text");
    val.setAttribute("x", String(cx));
    val.setAttribute("y", String(y - 6));
    val.setAttribute("text-anchor", "middle");
    val.setAttribute("fill", "#F8FAFC");
    val.setAttribute("font-size", "11");
    val.setAttribute("font-weight", "600");
    val.textContent = String(item.value);
    svg.appendChild(val);

    const label = document.createElementNS(ns, "text");
    label.setAttribute("x", String(cx));
    label.setAttribute("y", String(height - 10));
    label.setAttribute("text-anchor", "middle");
    label.setAttribute("fill", "#94A3B8");
    label.setAttribute("font-size", "11");
    label.textContent = item.label.length > 10 ? `${item.label.slice(0, 9)}…` : item.label;
    svg.appendChild(label);
  });

  return svg;
}
