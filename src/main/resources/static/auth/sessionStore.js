/* Milestone 1 mock session. Real JWT refresh lands in Phase 11.
   Shape: { token, customer: { id, name, email, role } }  role: ADMIN|TELLER|CUSTOMER */
const KEY = "BANK_SESSION";
export const ROLES = ["ADMIN", "TELLER", "CUSTOMER"];

export const sessionStore = {
  get() {
    try { return JSON.parse(localStorage.getItem(KEY)); } catch { return null; }
  },
  set(session) {
    localStorage.setItem(KEY, JSON.stringify(session));
    window.dispatchEvent(new CustomEvent("session-changed"));
  },
  clear() {
    localStorage.removeItem(KEY);
    window.dispatchEvent(new CustomEvent("session-changed"));
  },
  isAuthenticated() { return !!this.get()?.customer; },
  getCustomer() { return this.get()?.customer || null; },
  getRole() { return this.get()?.customer?.role || null; },
  hasRole(...roles) {
    if (!roles.length) return true;
    const r = this.getRole();
    return !!r && roles.includes(r);
  },
};
