import api from "../api/bankApi.js";
import { sessionStore } from "../auth/sessionStore.js";
import "../components/KpiCard/KpiCard.js";
import "../components/AccountsTable/AccountsTable.js";

export function AccountsPage({ outlet, query, router }) {
  const canCreate = sessionStore.hasRole("ADMIN", "TELLER");

  outlet.innerHTML = `
    ${query.get("denied") === "1"
      ? `<div class="banner banner--error" role="alert" style="margin-bottom:16px;">
           Access denied for your role (<strong>${sessionStore.getRole()}</strong>).
         </div>` : ""}
    <h1 class="page-title">Accounts</h1>

    <section class="grid grid-4" style="margin-bottom:24px;">
      <kpi-card id="kpi-total"    label="Total balance" currency loading></kpi-card>
      <kpi-card id="kpi-accounts" label="Accounts" loading></kpi-card>
      <kpi-card id="kpi-savings"  label="Savings" currency loading></kpi-card>
      <kpi-card id="kpi-current"  label="Current" currency loading></kpi-card>
    </section>

    <accounts-table id="table" ${canCreate ? "" : "no-create"} loading></accounts-table>`;

  const table = outlet.querySelector("#table");
  const onSelect = (e) =>
    router.navigate(`/accounts/${encodeURIComponent(e.detail.accountNumber)}/statement`);
  const onCreate = () => router.navigate("/accounts/new");
  table.addEventListener("select-statement", onSelect);
  table.addEventListener("open-create", onCreate);

  (async () => {
    try {
      const accounts = await api.accounts.list();
      const total = accounts.reduce((s, a) => s + a.balance, 0);
      const savings = accounts.filter(a => a.accountType === "SAVINGS")
                              .reduce((s, a) => s + a.balance, 0);
      outlet.querySelector("#kpi-total").data    = { value: total, loading: false };
      outlet.querySelector("#kpi-accounts").data = { value: accounts.length, loading: false };
      outlet.querySelector("#kpi-savings").data  = { value: savings, loading: false };
      outlet.querySelector("#kpi-current").data  = { value: total - savings, loading: false };
      table.removeAttribute("loading");
      table.accounts = accounts;
    } catch (err) {
      ["kpi-total", "kpi-accounts", "kpi-savings", "kpi-current"]
        .forEach(id => outlet.querySelector("#" + id).data = { loading: false });
      table.removeAttribute("loading");
      table.setAttribute("error", err.message || "Failed to load accounts.");
    }
  })();

  return () => {
    table.removeEventListener("select-statement", onSelect);
    table.removeEventListener("open-create", onCreate);
  };
}
