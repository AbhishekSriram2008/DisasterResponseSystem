(() => {
  const STORAGE_KEY = "disaster_response_system_v2";

  const DEFAULT_SHELTERS = [
    {
      name: "City Community Hall",
      area: "Central",
      address: "12 Main Bazaar Rd, Central District",
      distanceKm: 0.9,
      availableBeds: 180,
      totalBeds: 300,
      contact: "044-2001-1101",
      amenities: "Food, Water, Medical Aid, Power",
    },
    {
      name: "Government High School Relief Camp",
      area: "Central",
      address: "48 Station Road, Central District",
      distanceKm: 1.6,
      availableBeds: 140,
      totalBeds: 250,
      contact: "044-2001-1102",
      amenities: "Food, Water, Blankets",
    },
    {
      name: "St. Mary's Auditorium",
      area: "South",
      address: "75 Gandhi Avenue, South Zone",
      distanceKm: 2.1,
      availableBeds: 210,
      totalBeds: 350,
      contact: "044-2002-2201",
      amenities: "Food, Water, Medical Aid, Childcare",
    },
    {
      name: "North Zone Indoor Stadium",
      area: "North",
      address: "9 Ring Road, North Zone",
      distanceKm: 2.8,
      availableBeds: 320,
      totalBeds: 500,
      contact: "044-2003-3301",
      amenities: "Food, Water, Power, Charging",
    },
    {
      name: "Municipal Sports Complex",
      area: "East",
      address: "104 Lakeview Road, East Zone",
      distanceKm: 3.4,
      availableBeds: 195,
      totalBeds: 400,
      contact: "044-2004-4401",
      amenities: "Food, Water, Medical Aid, Toilets",
    },
    {
      name: "Westside Polytechnic College",
      area: "West",
      address: "22 Park Street, West Zone",
      distanceKm: 3.9,
      availableBeds: 260,
      totalBeds: 450,
      contact: "044-2005-5501",
      amenities: "Food, Water, Blankets, Power",
    },
    {
      name: "Harbor Cyclone Shelter",
      area: "Coastal",
      address: "5 Lighthouse Road, Coastal Belt",
      distanceKm: 4.5,
      availableBeds: 290,
      totalBeds: 600,
      contact: "044-2006-6601",
      amenities: "Reinforced Building, Water, Radio, Medical",
    },
    {
      name: "South Park Community Center",
      area: "South",
      address: "188 Temple Street, South Zone",
      distanceKm: 5.2,
      availableBeds: 95,
      totalBeds: 200,
      contact: "044-2002-2202",
      amenities: "Food, Water, First Aid",
    },
    {
      name: "Coastal Primary School Camp",
      area: "Coastal",
      address: "61 Beach Road, Coastal Belt",
      distanceKm: 6.1,
      availableBeds: 130,
      totalBeds: 220,
      contact: "044-2006-6602",
      amenities: "Food, Water, Elevated Floor",
    },
    {
      name: "Northside Public Library Hall",
      area: "North",
      address: "33 Market Lane, North Zone",
      distanceKm: 6.4,
      availableBeds: 80,
      totalBeds: 150,
      contact: "044-2003-3302",
      amenities: "Water, Seating, First Aid, Charging",
    },
  ];

  const DISASTER_TYPES = [
    "Flood",
    "Earthquake",
    "Cyclone",
    "Fire",
    "Landslide",
    "Other",
  ];

  const RESCUE_TEAMS = [
    "Medical & Ambulance Unit",
    "Fire & Rescue Squad",
    "Flood / Boat Rescue Team",
    "Search & Rescue Team (NDRF)",
    "Police Emergency Response",
    "Disaster Relief Unit",
  ];

  const ETA_OPTIONS = [
    "10 mins",
    "15 mins",
    "20 mins",
    "30 mins",
    "45 mins",
    "1 hour",
  ];

  const STATUS_OPTIONS = [
    "Reported",
    "Rescue Team Assigned",
    "In Progress",
    "Resolved",
  ];

  const AREAS = [
    "All Areas",
    "Central",
    "North",
    "South",
    "East",
    "West",
    "Coastal",
  ];

  function loadState() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (raw) {
        const parsed = JSON.parse(raw);
        if (parsed && typeof parsed === "object" && parsed.users && Array.isArray(parsed.incidents)) {
          return parsed;
        }
      }
    } catch (_) {
      // Ignore storage parse errors
    }
    return {
      users: { user: "user123" },
      incidents: [],
      nextId: 1,
    };
  }

  let db = loadState();
  let view = "login"; // "login" | "user" | "admin"
  let loginTab = "user"; // "user" | "admin"
  let currentUser = "";
  let selectedIncidentId = null;
  let adminSearch = "";
  let adminStatusFilter = "All Statuses";

  function saveState() {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(db));
    } catch (_) {
      // Ignore quota errors
    }
  }

  // Sync changes live across tabs in the same browser
  window.addEventListener("storage", (e) => {
    if (e.key === STORAGE_KEY) {
      db = loadState();
      if (view === "user" || view === "admin") {
        render();
      }
    }
  });

  const appEl = document.getElementById("app");
  const modalRoot = document.getElementById("modal-root");
  const toastRoot = document.getElementById("toast-root");

  function esc(str) {
    return String(str ?? "")
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function shieldSvg(size = 34) {
    return `
      <svg width="${size}" height="${size}" viewBox="0 0 64 64" fill="none" aria-hidden="true">
        <path d="M32 4L57 14L54 37C50 51 41 58 32 61C23 58 14 51 10 37L7 14L32 4Z"
              fill="#dc2626" stroke="#ffffff" stroke-width="3.2" stroke-linejoin="round"/>
        <rect x="27" y="19" width="10" height="26" rx="2" fill="#ffffff"/>
        <rect x="19" y="27" width="26" height="10" rx="2" fill="#ffffff"/>
      </svg>`;
  }

  function statusBadge(status) {
    const s = String(status || "");
    let cls = "badge-reported";
    if (s === "Rescue Team Assigned") cls = "badge-assigned";
    else if (s === "In Progress") cls = "badge-progress";
    else if (s === "Resolved") cls = "badge-resolved";
    return `<span class="badge ${cls}">${esc(s)}</span>`;
  }

  function showToast(msg, type = "info") {
    const t = document.createElement("div");
    t.className = `toast ${type === "success" ? "success" : type === "error" ? "error" : ""}`;
    t.textContent = msg;
    toastRoot.appendChild(t);
    setTimeout(() => {
      t.remove();
    }, 3600);
  }

  function closeModal() {
    modalRoot.innerHTML = "";
  }

  function openModal({ title, subtitle = "", size = "", bodyHtml, footerHtml = "", betweenFooter = false, onMount }) {
    modalRoot.innerHTML = `
      <div class="modal-backdrop" id="modal-backdrop">
        <div class="modal ${size}" role="dialog" aria-modal="true" aria-label="${esc(title)}">
          <div class="modal-header">
            <div>
              <h3>${esc(title)}</h3>
              ${subtitle ? `<p>${esc(subtitle)}</p>` : ""}
            </div>
            <button type="button" class="modal-close" id="modal-close-x">CLOSE</button>
          </div>
          <div class="modal-body">${bodyHtml}</div>
          ${footerHtml ? `<div class="modal-footer ${betweenFooter ? "between" : ""}">${footerHtml}</div>` : ""}
        </div>
      </div>`;

    document.getElementById("modal-close-x").addEventListener("click", closeModal);
    document.getElementById("modal-backdrop").addEventListener("click", (e) => {
      if (e.target.id === "modal-backdrop") closeModal();
    });
    if (typeof onMount === "function") onMount(modalRoot);
  }

  function topBarHtml(subtitle, badgeText, rightButtonHtml) {
    return `
      <header class="topbar">
        <div class="brand">
          ${shieldSvg(36)}
          <div class="brand-titles">
            <h1>DISASTER ALERT &amp; EMERGENCY RESPONSE</h1>
            <p>${esc(subtitle)}</p>
          </div>
        </div>
        <div class="topbar-right">
          ${badgeText ? `<span class="role-badge">${esc(badgeText)}</span>` : ""}
          ${rightButtonHtml || ""}
        </div>
      </header>`;
  }

  function findIncident(id) {
    return db.incidents.find((i) => i.id === id) || null;
  }

  // ---------------- LOGIN ----------------

  function renderLogin() {
    const isAdmin = loginTab === "admin";
    appEl.innerHTML = `
      ${topBarHtml(
        "Integrated Emergency Operations & Shelter Directory",
        "PUBLIC ACCESS",
        `<button type="button" class="btn btn-dark" id="nav-shelters">NEARBY SHELTERS</button>`
      )}
      <main class="login-stage">
        <div class="login-split">
          <section class="hero-card">
            <div>
              ${shieldSvg(58)}
              <h2>Rapid Disaster Reporting<br>&amp; Rescue Coordination</h2>
              <p>Report floods, fires, earthquakes, and other emergencies in seconds. Track rescue team dispatch live across tabs and locate nearby emergency shelters.</p>
            </div>
            <div>
              <div class="hero-stats">
                <div class="hero-stat">
                  <strong>${DEFAULT_SHELTERS.length}</strong>
                  <span>Shelters Ready</span>
                </div>
                <div class="hero-stat">
                  <strong>24 / 7</strong>
                  <span>Response Line</span>
                </div>
                <div class="hero-stat">
                  <strong>${DISASTER_TYPES.length}</strong>
                  <span>Hazard Types</span>
                </div>
              </div>
              <button type="button" class="btn btn-danger btn-block" id="hero-shelters">FIND NEARBY SHELTERS</button>
            </div>
          </section>

          <section class="auth-card">
            <div>
              <div class="tab-bar" role="tablist">
                <button type="button" class="tab-btn ${!isAdmin ? "active" : ""}" id="tab-user" role="tab">User Sign In</button>
                <button type="button" class="tab-btn ${isAdmin ? "active" : ""}" id="tab-admin" role="tab">Administrator</button>
              </div>
            </div>

            <form id="login-form">
              <h2 class="auth-heading">${isAdmin ? "Administrator Console" : "Sign in to your account"}</h2>
              <p class="auth-sub">${isAdmin
                ? "Manage incoming emergency reports and dispatch rescue teams."
                : "Report emergencies, track rescue dispatches, and view shelters."}</p>

              <div class="form-group">
                <label class="field-label" for="login-username">${isAdmin ? "Admin Username" : "Username"}</label>
                <input class="input" id="login-username" type="text" autocomplete="username" placeholder="${isAdmin ? "admin" : "user"}" required />
              </div>

              <div class="form-group">
                <label class="field-label" for="login-password">${isAdmin ? "Admin Password" : "Password"}</label>
                <input class="input" id="login-password" type="password" autocomplete="current-password" placeholder="Enter password" required />
              </div>

              <button type="submit" class="btn btn-primary btn-block">${isAdmin ? "SIGN IN AS ADMIN" : "SIGN IN AS USER"}</button>
              ${!isAdmin
                ? `<button type="button" class="btn btn-secondary btn-block" id="open-register" style="margin-top:10px;">CREATE NEW ACCOUNT</button>`
                : ""}
            </form>

            <div class="demo-hint">Demo logins &mdash; User: <strong>user / user123</strong> &nbsp;|&nbsp; Admin: <strong>admin / admin123</strong></div>
          </section>
        </div>
      </main>
      <div class="page-note">Demo web edition: data is stored locally in your browser (syncs live across tabs on the same device).</div>
      <footer class="hotline-footer">EMERGENCY HOTLINES &nbsp;&mdash;&nbsp; Police: 100 &nbsp;|&nbsp; Fire Service: 101 &nbsp;|&nbsp; Ambulance: 108</footer>
    `;

    document.getElementById("nav-shelters").addEventListener("click", () => openSheltersModal(""));
    document.getElementById("hero-shelters").addEventListener("click", () => openSheltersModal(""));
    document.getElementById("tab-user").addEventListener("click", () => {
      loginTab = "user";
      render();
    });
    document.getElementById("tab-admin").addEventListener("click", () => {
      loginTab = "admin";
      render();
    });

    const regBtn = document.getElementById("open-register");
    if (regBtn) regBtn.addEventListener("click", openRegisterModal);

    document.getElementById("login-form").addEventListener("submit", (e) => {
      e.preventDefault();
      const u = document.getElementById("login-username").value.trim();
      const p = document.getElementById("login-password").value;

      if (isAdmin) {
        if (u === "admin" && p === "admin123") {
          currentUser = "";
          selectedIncidentId = null;
          view = "admin";
          render();
        } else {
          showToast("Invalid administrator credentials.", "error");
        }
      } else {
        if (Object.prototype.hasOwnProperty.call(db.users, u) && db.users[u] === p) {
          currentUser = u;
          selectedIncidentId = null;
          view = "user";
          render();
        } else {
          showToast("Invalid username or password.", "error");
        }
      }
    });
  }

  function openRegisterModal() {
    openModal({
      title: "Create Account",
      subtitle: "Register a citizen account to submit and track emergency reports.",
      bodyHtml: `
        <form id="register-form">
          <div class="form-group">
            <label class="field-label" for="reg-user">Username</label>
            <input class="input" id="reg-user" type="text" placeholder="Choose a username" required />
          </div>
          <div class="form-group" style="margin-bottom:0;">
            <label class="field-label" for="reg-pass">Password</label>
            <input class="input" id="reg-pass" type="password" placeholder="Choose a password" required />
          </div>
        </form>`,
      footerHtml: `
        <button type="button" class="btn btn-secondary" id="reg-cancel">CANCEL</button>
        <button type="button" class="btn btn-primary" id="reg-submit">CREATE ACCOUNT</button>`,
      onMount: () => {
        document.getElementById("reg-cancel").addEventListener("click", closeModal);
        const submit = () => {
          const u = document.getElementById("reg-user").value.trim();
          const p = document.getElementById("reg-pass").value;
          if (!u || !p) {
            showToast("Please enter both a username and password.", "error");
            return;
          }
          if (Object.prototype.hasOwnProperty.call(db.users, u)) {
            showToast("That username is already taken.", "error");
            return;
          }
          db.users[u] = p;
          saveState();
          closeModal();
          showToast(`Account created! You can now sign in as "${u}".`, "success");
        };
        document.getElementById("reg-submit").addEventListener("click", submit);
        document.getElementById("register-form").addEventListener("submit", (e) => {
          e.preventDefault();
          submit();
        });
      },
    });
  }

  // ---------------- USER DASHBOARD ----------------

  function renderUserDashboard() {
    const mine = db.incidents.filter((i) => i.reportedBy === currentUser);
    let pending = 0;
    let rescued = 0;
    let resolved = 0;
    const newlyDispatched = [];
    let latestActive = null;

    for (const i of mine) {
      const assigned = i.rescueTeam && i.rescueTeam !== "Not Assigned";
      if (i.status === "Resolved") resolved++;
      else if (assigned) {
        rescued++;
        latestActive = i;
      } else pending++;
      if (assigned && !i.rescueNotified) newlyDispatched.push(i);
    }

    const rowsHtml = mine.length === 0
      ? `<tr class="empty-row"><td colspan="8">No emergency reports submitted yet. Click <strong>REPORT EMERGENCY</strong> if you need help.</td></tr>`
      : mine.map((i) => `
          <tr data-id="${i.id}" class="${selectedIncidentId === i.id ? "selected" : ""}">
            <td class="col-id">#${i.id}</td>
            <td>${esc(i.type)}</td>
            <td>${esc(i.location)}</td>
            <td>${esc(i.description)}</td>
            <td>${statusBadge(i.status)}</td>
            <td>${esc(i.rescueTeam || "Not Assigned")}</td>
            <td>${esc(i.rescueEta || "-")}</td>
            <td>${esc(i.rescueMessage || "-")}</td>
          </tr>`).join("");

    const bannerHtml = rescued > 0 && latestActive ? `
      <div class="rescue-banner">
        <div class="rescue-banner-text">
          ${rescued === 1
            ? `RESCUE ON THE WAY &mdash; Report #${latestActive.id} (${esc(latestActive.type)} at ${esc(latestActive.location)}) &nbsp;|&nbsp; Team: ${esc(latestActive.rescueTeam)} &nbsp;|&nbsp; ETA: ${esc(latestActive.rescueEta)}`
            : `${rescued} ACTIVE RESCUE DISPATCHES &mdash; Latest: Report #${latestActive.id} (${esc(latestActive.rescueTeam)}, ETA: ${esc(latestActive.rescueEta)})`}
        </div>
        <button type="button" class="btn btn-success btn-sm" id="banner-details">VIEW DETAILS</button>
      </div>` : "";

    appEl.innerHTML = `
      ${topBarHtml(
        `Citizen Emergency Portal — Signed in as ${currentUser}`,
        `USER: ${currentUser.toUpperCase()}`,
        `<button type="button" class="btn btn-dark" id="btn-logout">LOGOUT</button>`
      )}
      <main class="page-body">
        <section class="kpi-grid">
          <div class="kpi-card">
            <div class="kpi-title">My Reports</div>
            <div class="kpi-value">${mine.length}</div>
            <div class="kpi-note">Total emergencies submitted</div>
          </div>
          <div class="kpi-card amber">
            <div class="kpi-title">Awaiting Dispatch</div>
            <div class="kpi-value">${pending}</div>
            <div class="kpi-note">Pending admin review</div>
          </div>
          <div class="kpi-card green">
            <div class="kpi-title">Rescue Dispatched</div>
            <div class="kpi-value">${rescued}</div>
            <div class="kpi-note">Active rescue teams en route</div>
          </div>
          <div class="kpi-card muted">
            <div class="kpi-title">Resolved</div>
            <div class="kpi-value">${resolved}</div>
            <div class="kpi-note">Completed incidents</div>
          </div>
        </section>

        ${bannerHtml}

        <section class="table-card">
          <div class="card-header">
            <div>
              <h2>My Emergency Reports</h2>
              <p>${mine.length === 0 ? "Submit a report to notify the command center." : "Click a row to select or double-click for full rescue dispatch instructions."}</p>
            </div>
            <div class="actions-row">
              <button type="button" class="btn btn-danger" id="btn-report">REPORT EMERGENCY</button>
              <button type="button" class="btn btn-success" id="btn-rescue-info">VIEW RESCUE INFO</button>
              <button type="button" class="btn btn-primary" id="btn-shelters">NEARBY SHELTERS</button>
              <button type="button" class="btn btn-secondary" id="btn-refresh">REFRESH</button>
              <button type="button" class="btn btn-secondary" id="btn-contacts">CONTACTS</button>
            </div>
          </div>
          <div class="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Disaster Type</th>
                  <th>Location</th>
                  <th>Description</th>
                  <th>Status</th>
                  <th>Rescue Team</th>
                  <th>ETA</th>
                  <th>Rescue Message</th>
                </tr>
              </thead>
              <tbody id="user-tbody">${rowsHtml}</tbody>
            </table>
          </div>
        </section>
      </main>
      <div class="page-note">Demo web edition &middot; Tip: Open this link in another tab as Admin to test live rescue dispatch.</div>
    `;

    document.getElementById("btn-logout").addEventListener("click", () => {
      currentUser = "";
      selectedIncidentId = null;
      view = "login";
      render();
    });
    document.getElementById("btn-report").addEventListener("click", openReportModal);
    document.getElementById("btn-refresh").addEventListener("click", render);
    document.getElementById("btn-contacts").addEventListener("click", openContactsModal);
    document.getElementById("btn-shelters").addEventListener("click", () => {
      const latestLoc = mine.length > 0 ? mine[mine.length - 1].location : "";
      openSheltersModal(latestLoc);
    });
    document.getElementById("btn-rescue-info").addEventListener("click", () => {
      const target = findIncident(selectedIncidentId) || mine[mine.length - 1] || null;
      if (!target) {
        showToast("No report selected yet.");
        return;
      }
      openRescueDetailsModal(target);
    });

    const bannerBtn = document.getElementById("banner-details");
    if (bannerBtn && latestActive) {
      bannerBtn.addEventListener("click", () => openRescueDetailsModal(latestActive));
    }

    document.querySelectorAll("#user-tbody tr[data-id]").forEach((tr) => {
      tr.addEventListener("click", () => {
        selectedIncidentId = Number(tr.dataset.id);
        document.querySelectorAll("#user-tbody tr").forEach((r) => r.classList.remove("selected"));
        tr.classList.add("selected");
      });
      tr.addEventListener("dblclick", () => {
        const target = findIncident(Number(tr.dataset.id));
        if (target) openRescueDetailsModal(target);
      });
    });

    if (newlyDispatched.length > 0) {
      for (const inc of newlyDispatched) inc.rescueNotified = true;
      saveState();
      const first = newlyDispatched[0];
      openModal({
        title: "RESCUE DISPATCHED TO YOU!",
        subtitle: `Update for ${newlyDispatched.length} emergency report(s)`,
        bodyHtml: newlyDispatched.map((inc) => `
          <div class="note-box green">
            <strong>Report #${inc.id} (${esc(inc.type)} at ${esc(inc.location)})</strong><br/>
            Rescue Team: <strong>${esc(inc.rescueTeam)}</strong><br/>
            Estimated Arrival: <strong>${esc(inc.rescueEta)}</strong><br/>
            Instructions: ${esc(inc.rescueMessage || "Stay safe and keep your phone reachable.")}
          </div>`).join(""),
        footerHtml: `
          <button type="button" class="btn btn-secondary" id="alert-shelters">NEARBY SHELTERS</button>
          <button type="button" class="btn btn-success" id="alert-ok">GOT IT</button>`,
        onMount: () => {
          document.getElementById("alert-ok").addEventListener("click", closeModal);
          document.getElementById("alert-shelters").addEventListener("click", () => {
            closeModal();
            openSheltersModal(first.location);
          });
        },
      });
    }
  }

  // ---------------- ADMIN DASHBOARD ----------------

  function renderAdminDashboard() {
    const total = db.incidents.length;
    let awaiting = 0;
    let dispatched = 0;
    let resolved = 0;
    for (const i of db.incidents) {
      if (i.status === "Resolved") resolved++;
      else if (i.rescueTeam && i.rescueTeam !== "Not Assigned") dispatched++;
      else awaiting++;
    }

    const q = adminSearch.trim().toLowerCase();
    const filtered = db.incidents.filter((i) => {
      const statusOk = adminStatusFilter === "All Statuses" || i.status === adminStatusFilter;
      const queryOk = !q
        || String(i.id).includes(q)
        || i.type.toLowerCase().includes(q)
        || i.location.toLowerCase().includes(q)
        || i.description.toLowerCase().includes(q)
        || i.reportedBy.toLowerCase().includes(q)
        || (i.rescueTeam || "").toLowerCase().includes(q);
      return statusOk && queryOk;
    });

    const rowsHtml = filtered.length === 0
      ? `<tr class="empty-row"><td colspan="8">${total === 0 ? "No emergency reports yet." : "No reports match your current filter."}</td></tr>`
      : filtered.map((i) => `
          <tr data-id="${i.id}" class="${selectedIncidentId === i.id ? "selected" : ""}">
            <td class="col-id">#${i.id}</td>
            <td>${esc(i.type)}</td>
            <td>${esc(i.location)}</td>
            <td>${esc(i.description)}</td>
            <td>${esc(i.reportedBy)}</td>
            <td>${statusBadge(i.status)}</td>
            <td>${esc(i.rescueTeam || "Not Assigned")}</td>
            <td>${esc(i.rescueEta || "-")}</td>
          </tr>`).join("");

    appEl.innerHTML = `
      ${topBarHtml(
        "Administrator Command Center — Incident Triage & Rescue Dispatch",
        "ADMINISTRATOR",
        `<button type="button" class="btn btn-dark" id="btn-logout">LOGOUT</button>`
      )}
      <main class="page-body">
        <section class="kpi-grid">
          <div class="kpi-card">
            <div class="kpi-title">Total Reports</div>
            <div class="kpi-value">${total}</div>
            <div class="kpi-note">All submitted incidents</div>
          </div>
          <div class="kpi-card red">
            <div class="kpi-title">Awaiting Action</div>
            <div class="kpi-value">${awaiting}</div>
            <div class="kpi-note">Need rescue assignment</div>
          </div>
          <div class="kpi-card green">
            <div class="kpi-title">Rescue Dispatched</div>
            <div class="kpi-value">${dispatched}</div>
            <div class="kpi-note">Active teams in the field</div>
          </div>
          <div class="kpi-card muted">
            <div class="kpi-title">Resolved</div>
            <div class="kpi-value">${resolved}</div>
            <div class="kpi-note">Closed emergency cases</div>
          </div>
        </section>

        <section class="table-card">
          <div class="card-header">
            <div>
              <h2>Incoming Emergency Reports</h2>
              <p>${total === 0 ? "Waiting for citizen reports." : `Showing ${filtered.length} of ${total} report(s) — double-click a row to dispatch rescue.`}</p>
            </div>
            <div class="actions-row">
              <button type="button" class="btn btn-success" id="btn-dispatch">DISPATCH RESCUE</button>
              <button type="button" class="btn btn-primary" id="btn-status">UPDATE STATUS</button>
              <button type="button" class="btn btn-secondary" id="btn-shelters">NEARBY SHELTERS</button>
              <button type="button" class="btn btn-secondary" id="btn-refresh">REFRESH</button>
              <button type="button" class="btn btn-secondary" id="btn-contacts">CONTACTS</button>
            </div>
          </div>

          <div class="filter-row">
            <label for="admin-search">Search:</label>
            <input class="input" id="admin-search" type="text" value="${esc(adminSearch)}" placeholder="ID, type, location, user..." />
            <label for="admin-status">Status:</label>
            <select class="select" id="admin-status">
              <option ${adminStatusFilter === "All Statuses" ? "selected" : ""}>All Statuses</option>
              ${STATUS_OPTIONS.map((s) => `<option ${adminStatusFilter === s ? "selected" : ""}>${esc(s)}</option>`).join("")}
            </select>
            <button type="button" class="btn btn-primary btn-sm" id="btn-filter">FILTER</button>
            <button type="button" class="btn btn-secondary btn-sm" id="btn-clear">CLEAR</button>
          </div>

          <div class="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Disaster Type</th>
                  <th>Location</th>
                  <th>Description</th>
                  <th>Reported By</th>
                  <th>Status</th>
                  <th>Rescue Team</th>
                  <th>ETA</th>
                </tr>
              </thead>
              <tbody id="admin-tbody">${rowsHtml}</tbody>
            </table>
          </div>
        </section>
      </main>
      <div class="page-note">Demo web edition &middot; Changes sync live with any User tab open in the same browser.</div>
    `;

    document.getElementById("btn-logout").addEventListener("click", () => {
      selectedIncidentId = null;
      view = "login";
      render();
    });
    document.getElementById("btn-refresh").addEventListener("click", render);
    document.getElementById("btn-contacts").addEventListener("click", openContactsModal);
    document.getElementById("btn-shelters").addEventListener("click", () => {
      const target = findIncident(selectedIncidentId);
      openSheltersModal(target ? target.location : "");
    });
    document.getElementById("btn-dispatch").addEventListener("click", () => {
      const target = findIncident(selectedIncidentId);
      if (!target) {
        showToast("Select a report row first to dispatch rescue.");
        return;
      }
      openDispatchModal(target);
    });
    document.getElementById("btn-status").addEventListener("click", () => {
      const target = findIncident(selectedIncidentId);
      if (!target) {
        showToast("Select a report row first to update status.");
        return;
      }
      openStatusModal(target);
    });

    const applyFilter = () => {
      adminSearch = document.getElementById("admin-search").value;
      adminStatusFilter = document.getElementById("admin-status").value;
      render();
    };
    document.getElementById("btn-filter").addEventListener("click", applyFilter);
    document.getElementById("admin-status").addEventListener("change", applyFilter);
    document.getElementById("admin-search").addEventListener("keydown", (e) => {
      if (e.key === "Enter") applyFilter();
    });
    document.getElementById("btn-clear").addEventListener("click", () => {
      adminSearch = "";
      adminStatusFilter = "All Statuses";
      render();
    });

    document.querySelectorAll("#admin-tbody tr[data-id]").forEach((tr) => {
      tr.addEventListener("click", () => {
        selectedIncidentId = Number(tr.dataset.id);
        document.querySelectorAll("#admin-tbody tr").forEach((r) => r.classList.remove("selected"));
        tr.classList.add("selected");
      });
      tr.addEventListener("dblclick", () => {
        const target = findIncident(Number(tr.dataset.id));
        if (target) openDispatchModal(target);
      });
    });
  }

  // ---------------- MODALS ----------------

  function openReportModal() {
    openModal({
      title: "Submit Emergency Report",
      subtitle: "Notify administrators immediately and request assistance.",
      bodyHtml: `
        <div class="alert-banner">For life-threatening emergencies, also call 100 / 101 / 108 immediately.</div>
        <form id="report-form">
          <div class="grid-2">
            <div class="form-group">
              <label class="field-label" for="rep-type">Disaster Type</label>
              <select class="select" id="rep-type">
                ${DISASTER_TYPES.map((t) => `<option>${esc(t)}</option>`).join("")}
              </select>
            </div>
            <div class="form-group">
              <label class="field-label" for="rep-loc">Location / Area</label>
              <input class="input" id="rep-loc" type="text" placeholder="e.g., Central, North Zone, Main St" required />
            </div>
          </div>
          <div class="form-group" style="margin-bottom:0;">
            <label class="field-label" for="rep-desc">Description</label>
            <textarea class="textarea" id="rep-desc" placeholder="Describe the situation, number of people affected, and immediate needs..." required></textarea>
          </div>
        </form>`,
      footerHtml: `
        <button type="button" class="btn btn-secondary" id="rep-cancel">CANCEL</button>
        <button type="button" class="btn btn-danger" id="rep-submit">SUBMIT REPORT</button>`,
      onMount: () => {
        document.getElementById("rep-cancel").addEventListener("click", closeModal);
        document.getElementById("rep-submit").addEventListener("click", () => {
          const type = document.getElementById("rep-type").value;
          const loc = document.getElementById("rep-loc").value.trim();
          const desc = document.getElementById("rep-desc").value.trim();
          if (!loc || !desc) {
            showToast("Please enter both location and description.", "error");
            return;
          }
          const inc = {
            id: db.nextId++,
            type,
            location: loc,
            description: desc,
            reportedBy: currentUser,
            status: "Reported",
            rescueTeam: "Not Assigned",
            rescueEta: "-",
            rescueMessage: "",
            rescueNotified: true,
          };
          db.incidents.push(inc);
          selectedIncidentId = inc.id;
          saveState();
          render();
          openModal({
            title: `Report #${inc.id} Submitted`,
            subtitle: `${inc.type} at ${inc.location}`,
            bodyHtml: `<div class="info-banner">Your emergency report has been logged. Would you like to view nearby emergency shelters for "${esc(inc.location)}" now?</div>`,
            footerHtml: `
              <button type="button" class="btn btn-secondary" id="after-close">NOT NOW</button>
              <button type="button" class="btn btn-primary" id="after-shelters">VIEW NEARBY SHELTERS</button>`,
            onMount: () => {
              document.getElementById("after-close").addEventListener("click", closeModal);
              document.getElementById("after-shelters").addEventListener("click", () => openSheltersModal(inc.location));
            },
          });
        });
      },
    });
  }

  function openDispatchModal(inc) {
    const defaultMsg = inc.rescueMessage ||
      `Rescue team has been dispatched to ${inc.location}. Please stay safe and keep your phone reachable.`;
    openModal({
      title: "Dispatch Rescue Team",
      subtitle: `Assign a team and notify "${inc.reportedBy}"`,
      bodyHtml: `
        <div class="info-banner">Report #${inc.id} &nbsp;&middot;&nbsp; ${esc(inc.type)} at ${esc(inc.location)} &nbsp;(User: ${esc(inc.reportedBy)})</div>
        <div class="grid-2">
          <div class="form-group" style="margin-bottom:0;">
            <label class="field-label" for="disp-team">Rescue Team</label>
            <select class="select" id="disp-team">
              ${RESCUE_TEAMS.map((t) => `<option ${inc.rescueTeam === t ? "selected" : ""}>${esc(t)}</option>`).join("")}
            </select>
          </div>
          <div class="form-group" style="margin-bottom:0;">
            <label class="field-label" for="disp-eta">Estimated Arrival (ETA)</label>
            <select class="select" id="disp-eta">
              ${ETA_OPTIONS.map((e) => `<option ${(inc.rescueEta !== "-" ? inc.rescueEta : "20 mins") === e ? "selected" : ""}>${esc(e)}</option>`).join("")}
            </select>
          </div>
        </div>
        <div class="form-group" style="margin-bottom:0;">
          <label class="field-label" for="disp-msg">Instructions to User</label>
          <textarea class="textarea" id="disp-msg">${esc(defaultMsg)}</textarea>
        </div>`,
      footerHtml: `
        <button type="button" class="btn btn-secondary" id="disp-cancel">CANCEL</button>
        <button type="button" class="btn btn-success" id="disp-submit">DISPATCH RESCUE</button>`,
      onMount: () => {
        document.getElementById("disp-cancel").addEventListener("click", closeModal);
        document.getElementById("disp-submit").addEventListener("click", () => {
          inc.rescueTeam = document.getElementById("disp-team").value;
          inc.rescueEta = document.getElementById("disp-eta").value;
          inc.rescueMessage = document.getElementById("disp-msg").value.trim();
          inc.status = "Rescue Team Assigned";
          inc.rescueNotified = false;
          saveState();
          closeModal();
          render();
          showToast(`Rescue dispatched to ${inc.reportedBy} (ETA: ${inc.rescueEta})`, "success");
        });
      },
    });
  }

  function openStatusModal(inc) {
    openModal({
      title: `Update Status — Report #${inc.id}`,
      subtitle: `${inc.type} at ${inc.location}`,
      bodyHtml: `
        <div class="form-group" style="margin-bottom:0;">
          <label class="field-label" for="st-select">New Report Status</label>
          <select class="select" id="st-select">
            ${STATUS_OPTIONS.map((s) => `<option ${inc.status === s ? "selected" : ""}>${esc(s)}</option>`).join("")}
          </select>
        </div>`,
      footerHtml: `
        <button type="button" class="btn btn-secondary" id="st-cancel">CANCEL</button>
        <button type="button" class="btn btn-primary" id="st-save">SAVE STATUS</button>`,
      onMount: () => {
        document.getElementById("st-cancel").addEventListener("click", closeModal);
        document.getElementById("st-save").addEventListener("click", () => {
          inc.status = document.getElementById("st-select").value;
          saveState();
          closeModal();
          render();
          showToast(`Report #${inc.id} updated to "${inc.status}".`, "success");
        });
      },
    });
  }

  function openRescueDetailsModal(inc) {
    const assigned = inc.rescueTeam && inc.rescueTeam !== "Not Assigned";
    openModal({
      title: `Rescue Dispatch Details — Report #${inc.id}`,
      subtitle: `${inc.type} at ${inc.location}`,
      bodyHtml: `
        <div class="kv-grid">
          <div class="kv-key">Status</div>
          <div>${statusBadge(inc.status)}</div>
          <div class="kv-key">Location</div>
          <div>${esc(inc.location)}</div>
          ${assigned ? `
            <div class="kv-key">Assigned Team</div>
            <div><strong>${esc(inc.rescueTeam)}</strong></div>
            <div class="kv-key">Estimated Arrival</div>
            <div><strong style="color:var(--accent-green);">${esc(inc.rescueEta)}</strong></div>` : ""}
        </div>
        <div>
          <div class="field-label">${assigned ? "Instructions from Administrator" : "Next Steps"}</div>
          <div class="note-box ${assigned ? "green" : "amber"}">${esc(
            assigned
              ? (inc.rescueMessage || "Stay safe and keep your phone reachable.")
              : "No rescue team has been dispatched yet. Monitor this screen or call 100 / 101 / 108 in immediate danger."
          )}</div>
        </div>`,
      footerHtml: `
        <button type="button" class="btn btn-secondary" id="rd-shelters">NEARBY SHELTERS</button>
        <button type="button" class="btn btn-primary" id="rd-close">CLOSE</button>`,
      onMount: () => {
        document.getElementById("rd-close").addEventListener("click", closeModal);
        document.getElementById("rd-shelters").addEventListener("click", () => openSheltersModal(inc.location));
      },
    });
  }

  function openSheltersModal(initialLocation = "") {
    let query = String(initialLocation || "").trim();
    let area = "All Areas";

    openModal({
      title: "Nearby Emergency Shelters",
      subtitle: `Offline sample shelter directory (${DEFAULT_SHELTERS.length} shelters) — sorted by distance`,
      size: "modal-lg",
      betweenFooter: true,
      bodyHtml: `
        <div class="filter-row">
          <label for="sh-query">Location:</label>
          <input class="input" id="sh-query" type="text" value="${esc(query)}" placeholder="Search area, name, or amenity..." />
          <label for="sh-area">Area:</label>
          <select class="select" id="sh-area">
            ${AREAS.map((a) => `<option>${esc(a)}</option>`).join("")}
          </select>
          <button type="button" class="btn btn-primary btn-sm" id="sh-search">SEARCH</button>
          <button type="button" class="btn btn-secondary btn-sm" id="sh-all">SHOW ALL</button>
        </div>
        <div class="info-banner" id="sh-closest"></div>
        <div style="font-size:13px;font-weight:700;color:var(--primary-navy);" id="sh-status"></div>
        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Shelter Name</th>
                <th>Area</th>
                <th>Address</th>
                <th>Est. Distance</th>
                <th>Available Beds</th>
                <th>Contact</th>
                <th>Amenities</th>
              </tr>
            </thead>
            <tbody id="sh-tbody"></tbody>
          </table>
        </div>`,
      footerHtml: `
        <span class="footnote">Note: Offline sample directory. Verify live capacity with local authorities (100 / 101 / 108).</span>
        <button type="button" class="btn btn-primary" id="sh-close">CLOSE</button>`,
      onMount: () => {
        const tbody = document.getElementById("sh-tbody");
        const closest = document.getElementById("sh-closest");
        const status = document.getElementById("sh-status");
        const qInput = document.getElementById("sh-query");
        const aSelect = document.getElementById("sh-area");

        const populate = () => {
          const q = qInput.value.trim().toLowerCase();
          const a = aSelect.value;

          let matches = DEFAULT_SHELTERS.filter((s) => {
            const areaOk = a === "All Areas" || s.area.toLowerCase() === a.toLowerCase();
            const qOk = !q
              || s.name.toLowerCase().includes(q)
              || s.area.toLowerCase().includes(q)
              || s.address.toLowerCase().includes(q)
              || s.amenities.toLowerCase().includes(q);
            return areaOk && qOk;
          });

          let fallback = false;
          if (matches.length === 0) {
            fallback = true;
            matches = DEFAULT_SHELTERS.filter((s) => a === "All Areas" || s.area.toLowerCase() === a.toLowerCase());
            if (matches.length === 0) matches = [...DEFAULT_SHELTERS];
          }

          matches.sort((x, y) => x.distanceKm - y.distanceKm);

          const nearest = matches[0];
          closest.textContent = `CLOSEST SHELTER:  ${nearest.name} (${nearest.distanceKm.toFixed(1)} km)  ·  ${nearest.availableBeds} beds available  ·  Call: ${nearest.contact}`;

          if (fallback && q) {
            status.textContent = `No exact match for "${qInput.value.trim()}". Showing closest available shelters (${matches.length}):`;
          } else if (q || a !== "All Areas") {
            status.textContent = `Showing ${matches.length} matching shelter(s), sorted closest first:`;
          } else {
            status.textContent = `Showing all ${matches.length} shelters, sorted closest first:`;
          }

          tbody.innerHTML = matches.map((s) => `
            <tr>
              <td><strong>${esc(s.name)}</strong></td>
              <td>${esc(s.area)}</td>
              <td>${esc(s.address)}</td>
              <td>${s.distanceKm.toFixed(1)} km</td>
              <td><span class="badge ${s.availableBeds >= 150 ? "badge-beds-high" : "badge-beds-low"}">${s.availableBeds} / ${s.totalBeds}</span></td>
              <td>${esc(s.contact)}</td>
              <td>${esc(s.amenities)}</td>
            </tr>`).join("");
        };

        document.getElementById("sh-search").addEventListener("click", populate);
        qInput.addEventListener("keydown", (e) => {
          if (e.key === "Enter") populate();
        });
        aSelect.addEventListener("change", populate);
        document.getElementById("sh-all").addEventListener("click", () => {
          qInput.value = "";
          aSelect.value = "All Areas";
          populate();
        });
        document.getElementById("sh-close").addEventListener("click", closeModal);
        populate();
      },
    });
  }

  function openContactsModal() {
    openModal({
      title: "Emergency Contact Directory",
      subtitle: "24/7 Emergency Services",
      bodyHtml: `
        <div class="contact-row">
          <div>
            <div class="contact-name">Police</div>
            <div class="contact-desc">Law enforcement &amp; public safety</div>
          </div>
          <div class="contact-num">100</div>
        </div>
        <div class="contact-row fire">
          <div>
            <div class="contact-name">Fire Service</div>
            <div class="contact-desc">Fire, gas leaks &amp; technical rescue</div>
          </div>
          <div class="contact-num">101</div>
        </div>
        <div class="contact-row ambulance">
          <div>
            <div class="contact-name">Ambulance</div>
            <div class="contact-desc">Medical emergencies &amp; trauma care</div>
          </div>
          <div class="contact-num">108</div>
        </div>`,
      footerHtml: `
        <span class="footnote">For immediate danger, contact emergency services directly.</span>
        <button type="button" class="btn btn-primary" id="ct-close">CLOSE</button>`,
      betweenFooter: true,
      onMount: () => {
        document.getElementById("ct-close").addEventListener("click", closeModal);
      },
    });
  }

  function render() {
    if (view === "user") renderUserDashboard();
    else if (view === "admin") renderAdminDashboard();
    else renderLogin();
  }

  render();
})();
