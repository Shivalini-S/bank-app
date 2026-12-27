/* Hash router: /accounts/:id/statement params, guards, catch-all, page cleanup */
export class Router {
  #routes = [];
  #outlet = null;
  #shell = null;
  #cleanup = null;
  #listeners = new Set();
  #fallback;
  #handler = () => this.#onHashChange();

  constructor({ outlet, shell, fallback = () => null }) {
    this.#outlet = outlet;
    this.#shell = shell;
    this.#fallback = fallback;
  }

  routes(defs) { this.#routes = defs; return this; }

  start() {
    window.addEventListener("hashchange", this.#handler);
    if (!location.hash || location.hash === "#" || location.hash === "#/") {
      location.replace("#" + this.#fallback());
    } else {
      this.#onHashChange();
    }
  }

  navigate(path, { replace = false, query = null } = {}) {
    const qs = query ? "?" + new URLSearchParams(query) : "";
    const target = "#" + path + qs;
    if (replace) location.replace(target);
    else location.hash = target;
  }

  onChange(fn) { this.#listeners.add(fn); return () => this.#listeners.delete(fn); }

  #emit(ctx) { this.#listeners.forEach(fn => { try { fn(ctx); } catch (e) { console.error(e); } }); }

  async #onHashChange() {
    const raw = location.hash.slice(1) || "/";
    const [path, qs = ""] = raw.split("?");
    const query = new URLSearchParams(qs);

    const match = this.#match(path);
    if (!match) return location.replace("#" + this.#fallback());

    const { route, params } = match;
    const ctx = { path, params, query };

    for (const guard of route.guards || []) {
      const r = await guard(ctx);
      if (r !== true) return location.replace("#" + r);
    }

    if (typeof this.#cleanup === "function") {
      try { this.#cleanup(); } catch (e) { console.error("cleanup failed", e); }
    }
    this.#cleanup = null;

    this.#shell?.refreshAuthState?.();
    this.#shell?.setActiveRoute?.(route.name);
    this.#shell?.hideBanner?.();   // AccountsPage shows the "access denied" message

    try {
      this.#cleanup = await route.component({
        outlet: this.#outlet, params, query, router: this,
      }) || null;
    } catch (e) {
      console.error(`render failed for ${path}:`, e);
      this.#outlet.innerHTML =
        `<div class="banner banner--error" role="alert">Failed to load view</div>`;
    }

    this.#emit({ route, params, query, path });
  }

  #match(path) {
    for (const route of this.#routes) {
      const params = this.#matchPattern(route.path, path);
      if (params !== null) return { route, params };
    }
    return null;
  }

  #matchPattern(pattern, path) {
    const a = pattern.split("/").filter(Boolean);
    const b = path.split("/").filter(Boolean);
    if (a.length !== b.length) return null;
    const params = {};
    for (let i = 0; i < a.length; i++) {
      if (a[i].startsWith(":")) params[a[i].slice(1)] = decodeURIComponent(b[i]);
      else if (a[i] !== b[i]) return null;
    }
    return params;
  }
}
