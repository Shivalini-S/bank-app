/* Wires the default AppShell behavior: logout → clear session → login page,
   and pushes the logged-in role into user-role. Pages call bootShell() once. */
export function bootShell({ onNavigate } = {}) {
  const shell = document.querySelector("app-shell");
  if (!shell) return null;

  const customer = JSON.parse(localStorage.getItem("BANK_CUSTOMER") || "null");
  if (customer?.role) shell.setAttribute("user-role", customer.role);

  shell.addEventListener("logout", () => {
    localStorage.removeItem("BANK_TOKEN");
    localStorage.removeItem("BANK_CUSTOMER");
    location.href = "index.html";
  });

  if (onNavigate) shell.addEventListener("navigate", onNavigate);
  return shell;
}
