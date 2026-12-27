import { sessionStore } from "../auth/sessionStore.js";
import { LoginPage }       from "../pages/LoginPage.js";
import { AccountsPage }    from "../pages/AccountsPage.js";
import { OpenAccountPage } from "../pages/OpenAccountPage.js";
import { OperationsPage }  from "../pages/OperationsPage.js";
import { StatementPage }   from "../pages/StatementPage.js";
import { ReportsPage }     from "../pages/ReportsPage.js";

// Guards return true, or a redirect string
const requireAuth = (ctx) => {
  if (sessionStore.isAuthenticated()) return true;
  return `/login?next=${encodeURIComponent(ctx.path)}`;
};

const requireRole = (...roles) => (ctx) => {
  if (!sessionStore.isAuthenticated())
    return `/login?next=${encodeURIComponent(ctx.path)}`;
  if (!sessionStore.hasRole(...roles))
    return "/accounts?denied=1";
  return true;
};

const redirectIfAuthed = () => (sessionStore.isAuthenticated() ? "/accounts" : true);

export const routes = [
  { name: "login",        path: "/login",                  component: LoginPage,       guards: [redirectIfAuthed] },
  { name: "accounts",     path: "/accounts",               component: AccountsPage,    guards: [requireAuth] },
  { name: "accounts-new", path: "/accounts/new",           component: OpenAccountPage, guards: [requireRole("ADMIN", "TELLER")] },
  { name: "operations",   path: "/operations",             component: OperationsPage,  guards: [requireRole("ADMIN", "TELLER")] },
  { name: "statement",    path: "/accounts/:id/statement", component: StatementPage,   guards: [requireAuth] },
  { name: "reports",      path: "/reports",                component: ReportsPage,     guards: [requireRole("ADMIN", "TELLER")] },
];
