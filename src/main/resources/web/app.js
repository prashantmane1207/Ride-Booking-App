/* Chalo – frontend for the Hibernate ride booking project. Plain JS, no build step. */
(function () {
  var app = document.getElementById('app');
  var nav = document.getElementById('nav');
  var session = JSON.parse(localStorage.getItem('chalo') || 'null'); // {token, role, name}
  var timer = null;

  var VEH = { BIKE: ['🏍️', 'Bike'], AUTO: ['🛺', 'Auto'], CAR: ['🚕', 'Cab'] };
  var STATUS_TEXT = { BOOKED: 'Waiting for driver', ACCEPTED: 'Driver on the way', STARTED: 'On trip',
    COMPLETED: 'Completed', CANCELLED: 'Cancelled', REJECTED: 'Driver declined' };
  var PAY = { UPI: 'UPI', CASH: 'Cash', CARD: 'Card', WALLET: 'Wallet' };

  function esc(s) { return String(s == null ? '' : s).replace(/[&<>"']/g, function (c) {
    return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]; }); }
  function money(n) { return '₹' + Number(n).toLocaleString('en-IN', { maximumFractionDigits: 2 }); }

  function toast(msg, bad) {
    var t = document.createElement('div');
    t.className = 'toast' + (bad ? ' bad' : '');
    t.textContent = msg;
    document.getElementById('toasts').appendChild(t);
    setTimeout(function () { t.remove(); }, 4200);
  }

  function api(path, method, data) {
    var opt = { method: method || 'GET', headers: {} };
    if (session) opt.headers['X-Token'] = session.token;
    if (data) {
      opt.headers['Content-Type'] = 'application/x-www-form-urlencoded';
      opt.body = new URLSearchParams(data).toString();
    }
    return fetch('/api' + path, opt).then(function (r) {
      return r.json().then(function (j) {
        if (!r.ok) {
          if (r.status === 401 && session) { logout(true); }
          throw new Error(j.error || 'Request failed');
        }
        return j;
      });
    });
  }
  function fail(e) { toast(e.message || String(e), true); }

  function logout(expired) {
    session = null; localStorage.removeItem('chalo');
    if (expired) toast('Session ended, please log in again.', true);
    location.hash = '#/';
  }
  function setSession(token, role, name) {
    session = { token: token, role: role, name: name };
    localStorage.setItem('chalo', JSON.stringify(session));
  }

  // ---------------------------------------------------------------- shell
  function setNav(items, cur) {
    nav.innerHTML = items.map(function (i) {
      return '<a href="#/' + i[0] + '" class="' + (i[0] === cur ? 'on' : '') + '">' + i[1] + '</a>';
    }).join('') + (session ? '<button data-act="logout">Log out</button>' : '');
  }
  function bad(el, msg) { el.innerHTML = '<div class="empty"><b>Oops</b>' + esc(msg) + '</div>'; }
  function empty(t, s) { return '<div class="empty"><b>' + t + '</b>' + (s || '') + '</div>'; }
  function badge(s) { return '<span class="badge b-' + s + '">' + (STATUS_TEXT[s] || s) + '</span>'; }

  // ---------------------------------------------------------------- landing
  function landing() {
    setNav([['rider', 'Rider'], ['driver', 'Driver']], '');
    app.innerHTML =
      '<section class="hero"><span class="sticker">Pune &amp; beyond</span>' +
      '<h1>Where to today?</h1><p>Bike for the quick hop, auto for the lane roads, cab when it\'s pouring. ' +
      'Name your fare, a nearby driver picks it up.</p>' +
      '<div class="row"><a class="btn" href="#/rider">Book a ride</a><a class="btn alt" href="#/driver">Drive with us</a></div></section>' +
      '<h3 style="margin-top:34px">Drivers online right now</h3><div class="grid g3" id="avail"></div>' +
      '<div class="card flat" style="margin-top:26px"><h3>How it works</h3><ol class="steps">' +
      '<li><b>Sign up</b> with your email – takes a minute.</li>' +
      '<li><b>Pick your ride</b>, type pickup &amp; drop and the fare you\'re happy with.</li>' +
      '<li><b>The driver accepts</b>, you see their name, number and vehicle plate.</li>' +
      '<li><b>Ride, then pay</b> by UPI, cash, card or wallet.</li></ol></div>' +
      '<footer>Chalo · college project built on Hibernate &amp; PostgreSQL · <a href="#/admin">Admin</a></footer>';
    api('/availability').then(function (a) {
      document.getElementById('avail').innerHTML = Object.keys(VEH).map(function (k) {
        return '<div class="card vcard"><div class="em">' + VEH[k][0] + '</div><div class="n">' + a[k] +
          '</div><div class="muted">' + VEH[k][1] + (a[k] === 1 ? '' : 's') + ' free</div></div>';
      }).join('');
    }).catch(function () {});
  }

  // ---------------------------------------------------------------- auth screens
  function authPage(role, mode, prefill) {
    setNav([['rider', 'Rider'], ['driver', 'Driver']], role);
    prefill = prefill || {};
    var isR = role === 'rider', signup = mode === 'signup', h = '';
    h += '<div class="auth card"><h2>' + (isR ? 'Rider' : 'Driver') + (signup ? ' sign up' : ' log in') + '</h2>';
    h += '<div class="tabs"><button data-mode="login" class="' + (!signup ? 'on' : '') + '">Log in</button>' +
         '<button data-mode="signup" class="' + (signup ? 'on' : '') + '">Sign up</button></div>';
    h += '<form data-form="' + role + (signup ? 'Signup' : 'Login') + '">';
    if (isR && !signup)
      h += f('email', 'Email', 'email', prefill.email) + f('password', 'Password', 'password');
    if (isR && signup)
      h += f('name', 'Full name') + f('email', 'Email', 'email') + f('password', 'Password', 'password',
        '', 'At least 8 characters with a capital, a small letter, a number and one of * & % $ # @ ! + =');
    if (!isR && !signup)
      h += f('id', 'Driver ID', 'number', prefill.id) + f('contact', 'Registered mobile number', 'tel');
    if (!isR && signup)
      h += f('name', 'Full name') + f('email', 'Email', 'email') + f('contact', 'Mobile number', 'tel', '', '10 digits') +
        '<div class="card flat" style="padding:14px"><h3>Your vehicle <span class="muted small">(you can add it later too)</span></h3>' +
        f('vehicleNo', 'Vehicle number', 'text', '', 'Like MH12AB1234') +
        '<label>Vehicle type</label><select name="vehicleType"><option value="BIKE">Bike</option><option value="AUTO">Auto</option><option value="CAR">Cab</option></select></div>';
    h += '<button class="btn" style="margin-top:6px">' + (signup ? 'Create account' : 'Log in') + '</button></form></div>';
    app.innerHTML = h;
  }
  function f(name, label, type, val, hint) {
    return '<div class="field"><label>' + label + '</label><input name="' + name + '" type="' + (type || 'text') +
      '" value="' + esc(val || '') + '" ' + (name === 'vehicleNo' ? '' : 'required') + '>' +
      (hint ? '<div class="hint">' + hint + '</div>' : '') + '</div>';
  }

  // ---------------------------------------------------------------- rider
  var RIDER_TABS = [['rider/book', 'Book'], ['rider/rides', 'My rides'], ['rider/payments', 'Payments'], ['rider/profile', 'Profile']];

  function riderBook() {
    setNav(RIDER_TABS, 'rider/book');
    app.innerHTML = '<div id="live"></div>';
    function load() {
      Promise.all([api('/user/rides'), api('/availability')]).then(function (res) {
        var rides = res[0], av = res[1];
        var act = rides.filter(function (r) { return ['BOOKED', 'ACCEPTED', 'STARTED'].indexOf(r.status) > -1; })[0];
        var el = document.getElementById('live'); if (!el) return;
        if (act) { el.innerHTML = '<h2>Your ride</h2>' + rideCard(act, 'rider', true); return; }
        // don't wipe the form while the person is typing
        if (el.querySelector('form')) { updateAvail(av); return; }
        var last = rides[0];
        el.innerHTML = '<h2>Book a ride</h2>' +
          (last && last.status === 'COMPLETED' ? '<div class="card flat small">Last trip: ' + esc(last.source) + ' → ' + esc(last.destination) + ' · ' + money(last.fare) + ' · ' + esc(last.driver.name) + '</div>' : '') +
          (last && last.status === 'REJECTED' ? '<div class="card flat small">Your last driver declined. Try booking again.</div>' : '') +
          '<form class="card" data-form="book">' +
          '<div class="grid g2"><div class="field"><label>Pickup</label><input name="source" required placeholder="e.g. Shivajinagar Station"></div>' +
          '<div class="field"><label>Drop</label><input name="destination" required placeholder="e.g. Hinjewadi Phase 1"></div></div>' +
          '<label>Vehicle</label><div class="pick" id="vpick">' + Object.keys(VEH).map(function (k, i) {
            return '<div><input type="radio" name="vehicleType" id="v' + k + '" value="' + k + '"' + (i === 1 ? ' checked' : '') + '><label for="v' + k + '"><span class="em">' + VEH[k][0] + '</span>' + VEH[k][1] + '<small></small></label></div>';
          }).join('') + '</div>' +
          '<div class="grid g2" style="margin-top:16px"><div class="field"><label>Your fare offer (₹)</label><input name="fare" type="number" min="1" step="1" required placeholder="150"><div class="hint">The driver can accept or decline, so keep it fair.</div></div>' +
          '<div class="field"><label>Pay by</label><select name="payment">' + Object.keys(PAY).map(function (k) { return '<option value="' + k + '">' + PAY[k] + '</option>'; }).join('') + '</select></div></div>' +
          '<button class="btn">Find me a driver</button></form>';
        updateAvail(av);
      }).catch(function (e) { var el = document.getElementById('live'); if (el) bad(el, e.message); });
    }
    function updateAvail(av) {
      Object.keys(VEH).forEach(function (k) {
        var i = document.getElementById('v' + k); if (!i) return;
        i.disabled = av[k] === 0;
        i.nextElementSibling.querySelector('small').textContent = av[k] ? av[k] + ' nearby' : 'none free';
        if (i.disabled && i.checked) { var o = Object.keys(VEH).filter(function (x) { return av[x] > 0; })[0]; if (o) document.getElementById('v' + o).checked = true; }
      });
    }
    load(); timer = setInterval(load, 4000);
  }

  function rideCard(r, view, live) {
    var steps = ['BOOKED', 'ACCEPTED', 'STARTED', 'COMPLETED'], idx = steps.indexOf(r.status);
    var h = '<div class="card"><div class="ride"><div><div class="route">' + esc(r.source) + ' <span>→</span> ' + esc(r.destination) + '</div>' +
      '<div class="muted small">Ride #' + r.id + '</div></div><div style="text-align:right">' + badge(r.status) +
      '<div class="route" style="margin-top:6px">' + money(r.fare) + '</div></div></div>';
    if (live && idx > -1) h += '<div class="trail">' + steps.map(function (s, i) {
      return '<div class="' + (i <= idx ? 'done' : '') + '">' + ({ BOOKED: 'Booked', ACCEPTED: 'Accepted', STARTED: 'Riding', COMPLETED: 'Done' })[s] + '</div>'; }).join('') + '</div>';
    if (view === 'rider' && r.driver) {
      var hide = r.status === 'CANCELLED' || r.status === 'REJECTED';
      h += '<div class="who"><b>' + esc(r.driver.name) + '</b>' + (hide ? '' : ' · <a href="tel:' + esc(r.driver.contact) + '">' + esc(r.driver.contact) + '</a>') +
        (r.driver.vehicleNo ? '<br>' + VEH[r.driver.vehicleType][0] + ' <span class="plate">' + esc(r.driver.vehicleNo) + '</span>' : '') + '</div>';
    }
    if (view === 'driver' && r.user) h += '<div class="who">Rider: <b>' + esc(r.user.name) + '</b></div>';
    if (view === 'rider' && (r.status === 'BOOKED' || r.status === 'ACCEPTED'))
      h += '<div style="margin-top:12px"><button class="btn red sm" data-act="cancel" data-id="' + r.id + '">Cancel ride</button></div>';
    if (view === 'driver') h += driverButtons(r);
    return h + '</div>';
  }
  function driverButtons(r) {
    var b = function (a, t, c) { return '<button class="btn sm ' + (c || '') + '" data-act="ride-' + a + '" data-id="' + r.id + '">' + t + '</button> '; };
    if (r.status === 'BOOKED') return '<div class="row" style="margin-top:12px">' + b('accept', 'Accept', 'green') + b('reject', 'Decline', 'red') + '</div>';
    if (r.status === 'ACCEPTED') return '<div style="margin-top:12px">' + b('start', 'Start trip') + '</div>';
    if (r.status === 'STARTED') return '<div style="margin-top:12px">' + b('complete', 'Complete trip', 'green') + '</div>';
    return '';
  }

  function riderRides() {
    setNav(RIDER_TABS, 'rider/rides');
    app.innerHTML = '<h2>My rides</h2><div id="list"></div>';
    api('/user/rides').then(function (l) {
      document.getElementById('list').innerHTML = l.length ? l.map(function (r) { return rideCard(r, 'rider', false); }).join('') :
        empty('No rides yet', 'Your trips will show up here.');
    }).catch(fail);
  }
  function riderPayments() {
    setNav(RIDER_TABS, 'rider/payments');
    app.innerHTML = '<h2>Payments</h2><div id="list"></div>';
    api('/user/payments').then(function (l) {
      document.getElementById('list').innerHTML = l.length ? '<div class="scroll"><table><tr><th>Receipt</th><th>Paid by</th></tr>' +
        l.map(function (t) { return '<tr><td>#' + t.id + '</td><td>' + PAY[t.type] + '</td></tr>'; }).join('') + '</table></div>' :
        empty('Nothing paid yet', 'A payment record is saved every time you book.');
    }).catch(fail);
  }
  function riderProfile() {
    setNav(RIDER_TABS, 'rider/profile');
    app.innerHTML = '<h2>My profile</h2><div id="box"></div>';
    api('/user/me').then(function (u) {
      document.getElementById('box').innerHTML = '<form class="card" data-form="userUpdate"><div class="muted small" style="margin-bottom:10px">Rider #' + u.id + '</div>' +
        '<div class="field"><label>Name</label><input name="name" value="' + esc(u.name) + '" required></div>' +
        '<div class="field"><label>Email</label><input name="email" type="email" value="' + esc(u.email) + '" required></div>' +
        '<div class="field"><label>New password</label><input name="password" type="password" placeholder="leave blank to keep the same"></div>' +
        '<button class="btn">Save changes</button></form>';
    }).catch(fail);
  }

  // ---------------------------------------------------------------- driver
  var DRIVER_TABS = [['driver/home', 'Today'], ['driver/rides', 'Trips'], ['driver/vehicle', 'Vehicle'], ['driver/profile', 'Profile']];

  function driverHome() {
    setNav(DRIVER_TABS, 'driver/home');
    app.innerHTML = '<div id="live"></div>';
    function load() {
      Promise.all([api('/driver/me'), api('/driver/rides')]).then(function (res) {
        var d = res[0], rides = res[1], el = document.getElementById('live'); if (!el) return;
        var cur = rides.filter(function (r) { return ['BOOKED', 'ACCEPTED', 'STARTED'].indexOf(r.status) > -1; })[0];
        var done = rides.filter(function (r) { return r.status === 'COMPLETED'; });
        var earn = done.reduce(function (s, r) { return s + r.fare; }, 0);
        var online = d.status !== 'OFFLINE';
        el.innerHTML = '<h2>Hi ' + esc(d.name.split(' ')[0]) + '</h2>' +
          '<div class="card"><div class="big-status"><div class="switch">' +
          '<button class="offline ' + (!online ? 'on' : '') + '" data-act="status" data-v="OFFLINE">Offline</button>' +
          '<button class="online ' + (online ? 'on' : '') + '" data-act="status" data-v="AVAILABLE">Online</button></div>' +
          badge(d.status) + '<span class="muted small">Driver ID ' + d.id + '</span></div>' +
          (d.vehicle ? '<div class="who">' + VEH[d.vehicle.type][0] + ' ' + VEH[d.vehicle.type][1] + ' · <span class="plate">' + esc(d.vehicle.number) + '</span></div>' :
            '<div class="who">No vehicle yet – <a href="#/driver/vehicle">add one</a> to start taking rides.</div>') + '</div>' +
          (cur ? '<h3>Current trip</h3>' + rideCard(cur, 'driver', true) :
            '<div class="card flat">' + (d.status === 'AVAILABLE' ? empty('Waiting for a booking…', 'Stay on this page, new requests appear on their own.') : empty('You\'re offline', 'Go online to get ride requests.')) + '</div>') +
          '<div class="grid g2"><div class="card flat stat"><div class="n">' + done.length + '</div>trips completed</div>' +
          '<div class="card flat stat"><div class="n">' + money(earn) + '</div>earned so far</div></div>';
      }).catch(function (e) { var el = document.getElementById('live'); if (el) bad(el, e.message); });
    }
    load(); timer = setInterval(load, 4000);
    window.__reload = load;
  }
  function driverRides() {
    setNav(DRIVER_TABS, 'driver/rides');
    app.innerHTML = '<h2>Trips</h2><div id="list"></div>';
    api('/driver/rides').then(function (l) {
      document.getElementById('list').innerHTML = l.length ? l.map(function (r) { return rideCard(r, 'driver', false); }).join('') : empty('No trips yet');
    }).catch(fail);
  }
  function driverVehicle() {
    setNav(DRIVER_TABS, 'driver/vehicle');
    app.innerHTML = '<h2>My vehicle</h2><div id="box"></div>';
    api('/driver/me').then(function (d) {
      var v = d.vehicle;
      document.getElementById('box').innerHTML = '<form class="card" data-form="vehicle">' +
        f('vehicleNo', 'Vehicle number', 'text', v ? v.number : '', 'Like MH12AB1234').replace(' ', ' required ') +
        '<div class="field"><label>Type</label><select name="vehicleType">' + Object.keys(VEH).map(function (k) {
          return '<option value="' + k + '"' + (v && v.type === k ? ' selected' : '') + '>' + VEH[k][1] + '</option>'; }).join('') + '</select></div>' +
        '<button class="btn">' + (v ? 'Update vehicle' : 'Add vehicle') + '</button></form>';
    }).catch(fail);
  }
  function driverProfile() {
    setNav(DRIVER_TABS, 'driver/profile');
    app.innerHTML = '<h2>My profile</h2><div id="box"></div>';
    api('/driver/me').then(function (d) {
      document.getElementById('box').innerHTML = '<form class="card" data-form="driverUpdate"><div class="muted small" style="margin-bottom:10px">Driver ID ' + d.id + ' (use it to log in)</div>' +
        '<div class="field"><label>Name</label><input name="name" value="' + esc(d.name) + '" required></div>' +
        '<div class="field"><label>Email</label><input name="email" type="email" value="' + esc(d.email) + '" required></div>' +
        '<div class="field"><label>Mobile</label><input name="contact" value="' + esc(d.contact) + '" required></div>' +
        '<button class="btn">Save changes</button></form>';
    }).catch(fail);
  }

  // ---------------------------------------------------------------- admin
  var ADMIN_TABS = [['admin/overview', 'Overview'], ['admin/users', 'Riders'], ['admin/drivers', 'Drivers'],
    ['admin/vehicles', 'Vehicles'], ['admin/rides', 'Rides'], ['admin/payments', 'Payments']];

  function adminLogin() {
    setNav([['rider', 'Rider'], ['driver', 'Driver']], '');
    app.innerHTML = '<div class="auth card"><h2>Admin</h2><form data-form="adminLogin">' + f('password', 'Admin password', 'password') +
      '<button class="btn">Enter</button></form></div>';
  }
  function adminPage(tab) {
    setNav(ADMIN_TABS, 'admin/' + tab);
    app.innerHTML = '<h2>' + ADMIN_TABS.filter(function (t) { return t[0] === 'admin/' + tab; })[0][1] + '</h2><div id="box"></div>';
    var box = document.getElementById('box');
    if (tab === 'overview') {
      api('/admin/stats').then(function (s) {
        var cells = [['Riders', s.users], ['Drivers', s.drivers], ['Online now', s.online], ['Vehicles', s.vehicles],
          ['Rides booked', s.rides], ['Rides in progress', s.active], ['Completed', s.completed], ['Fare collected', money(s.revenue)]];
        box.innerHTML = '<div class="grid g3">' + cells.map(function (c) { return '<div class="card stat"><div class="n">' + c[1] + '</div>' + c[0] + '</div>'; }).join('') + '</div>';
      }).catch(fail); return;
    }
    var path = tab === 'payments' ? 'transactions' : tab;
    api('/admin/' + path).then(function (rows) {
      if (!rows.length) { box.innerHTML = empty('Nothing here yet'); return; }
      var cols, del = (tab === 'users' || tab === 'drivers' || tab === 'vehicles');
      if (tab === 'users') cols = [['ID', function (r) { return r.id; }], ['Name', function (r) { return esc(r.name); }], ['Email', function (r) { return esc(r.email); }]];
      if (tab === 'drivers') cols = [['ID', function (r) { return r.id; }], ['Name', function (r) { return esc(r.name); }], ['Email', function (r) { return esc(r.email); }],
        ['Mobile', function (r) { return esc(r.contact); }], ['Status', function (r) { return badge(r.status); }],
        ['Vehicle', function (r) { return r.vehicle ? esc(r.vehicle.number) + ' (' + VEH[r.vehicle.type][1] + ')' : '–'; }]];
      if (tab === 'vehicles') cols = [['ID', function (r) { return r.id; }], ['Number', function (r) { return '<span class="plate">' + esc(r.number) + '</span>'; }],
        ['Type', function (r) { return VEH[r.type][1]; }], ['Driver', function (r) { return r.driverName ? esc(r.driverName) + ' (#' + r.driverId + ')' : '–'; }]];
      if (tab === 'rides') cols = [['ID', function (r) { return r.id; }], ['Route', function (r) { return esc(r.source) + ' → ' + esc(r.destination); }],
        ['Fare', function (r) { return money(r.fare); }], ['Status', function (r) { return badge(r.status); }],
        ['Rider', function (r) { return r.user ? esc(r.user.name) : '–'; }], ['Driver', function (r) { return r.driver ? esc(r.driver.name) : '–'; }]];
      if (tab === 'payments') cols = [['ID', function (r) { return r.id; }], ['Method', function (r) { return PAY[r.type]; }],
        ['Rider', function (r) { return esc(r.userName || '–') + (r.userEmail ? '<br><span class="muted small">' + esc(r.userEmail) + '</span>' : ''); }]];
      box.innerHTML = '<div class="scroll"><table><tr>' + cols.map(function (c) { return '<th>' + c[0] + '</th>'; }).join('') + (del ? '<th></th>' : '') + '</tr>' +
        rows.map(function (r) { return '<tr>' + cols.map(function (c) { return '<td>' + c[1](r) + '</td>'; }).join('') +
          (del ? '<td><button class="btn red sm" data-act="del" data-t="' + tab + '" data-id="' + r.id + '">Delete</button></td>' : '') + '</tr>'; }).join('') + '</table></div>';
    }).catch(fail);
  }

  // ---------------------------------------------------------------- router
  function route() {
    clearInterval(timer); window.__reload = null;
    var p = (location.hash || '#/').slice(2).split('/'), a = p[0], b = p[1];
    var role = session && session.role;
    if (a === '') return landing();
    if (a === 'rider') return role === 'user' ? (b === 'rides' ? riderRides() : b === 'payments' ? riderPayments() : b === 'profile' ? riderProfile() : riderBook()) : authPage('rider', 'login');
    if (a === 'driver') return role === 'driver' ? (b === 'rides' ? driverRides() : b === 'vehicle' ? driverVehicle() : b === 'profile' ? driverProfile() : driverHome()) : authPage('driver', 'login');
    if (a === 'admin') return role === 'admin' ? adminPage(b || 'overview') : adminLogin();
    location.hash = '#/';
  }
  window.addEventListener('hashchange', route);

  // ---------------------------------------------------------------- actions
  var FORMS = {
    riderLogin: function (d) { return api('/login/user', 'POST', d).then(function (r) { setSession(r.token, 'user', r.user.name); toast('Welcome back, ' + r.user.name + '!'); location.hash = '#/rider/book'; }); },
    riderSignup: function (d) { return api('/register/user', 'POST', d).then(function () { toast('Account created. Please log in.'); authPage('rider', 'login', { email: d.email }); }); },
    driverLogin: function (d) { return api('/login/driver', 'POST', d).then(function (r) { setSession(r.token, 'driver', r.driver.name); toast('Welcome, ' + r.driver.name + '!'); location.hash = '#/driver/home'; }); },
    driverSignup: function (d) {
      if (!d.vehicleNo) { delete d.vehicleNo; delete d.vehicleType; }
      return api('/register/driver', 'POST', d).then(function (r) {
        authPage('driver', 'login', { id: r.driverId });
        app.querySelector('.auth').insertAdjacentHTML('afterbegin', '<div class="id-box">Your Driver ID<b>' + r.driverId + '</b><span class="small">Write it down – you log in with this ID and your mobile number.</span></div>');
      }); },
    adminLogin: function (d) { return api('/login/admin', 'POST', d).then(function (r) { setSession(r.token, 'admin', 'Admin'); location.hash = '#/admin/overview'; }); },
    book: function (d) { return api('/user/rides', 'POST', d).then(function () { toast('Ride booked! Waiting for the driver to accept.'); route(); }); },
    userUpdate: function (d) { if (!d.password) delete d.password; return api('/user/me', 'PUT', d).then(function (u) { session.name = u.name; localStorage.setItem('chalo', JSON.stringify(session)); toast('Profile saved.'); }); },
    driverUpdate: function (d) { return api('/driver/me', 'PUT', d).then(function () { toast('Profile saved.'); }); },
    vehicle: function (d) { return api('/driver/vehicle', 'POST', d).then(function () { toast('Vehicle saved.'); }); }
  };

  document.addEventListener('submit', function (e) {
    var form = e.target.closest('form[data-form]'); if (!form) return;
    e.preventDefault();
    var btn = form.querySelector('.btn'); if (btn) btn.disabled = true;
    var data = {}; new FormData(form).forEach(function (v, k) { data[k] = v; });
    FORMS[form.dataset.form](data).catch(fail).then(function () { if (btn) btn.disabled = false; });
  });

  document.addEventListener('click', function (e) {
    var m = e.target.closest('[data-mode]');
    if (m) { var role = location.hash.indexOf('driver') > -1 ? 'driver' : 'rider'; return authPage(role, m.dataset.mode); }
    var el = e.target.closest('[data-act]'); if (!el) return;
    var act = el.dataset.act, id = el.dataset.id, done = function (msg) { return function () { if (msg) toast(msg); route(); }; };
    if (act === 'logout') { api('/logout', 'POST').catch(function () {}); logout(); }
    else if (act === 'cancel') { if (confirm('Cancel this ride?')) api('/user/rides/' + id + '/cancel', 'POST').then(done('Ride cancelled.')).catch(fail); }
    else if (act.indexOf('ride-') === 0) api('/driver/rides/' + id + '/' + act.slice(5), 'POST').then(done()).catch(fail);
    else if (act === 'status') api('/driver/status', 'POST', { status: el.dataset.v }).then(done()).catch(fail);
    else if (act === 'del') {
      if (confirm('Delete #' + id + '? This also removes linked records and cannot be undone.'))
        api('/admin/' + el.dataset.t + '/' + id, 'DELETE').then(done('Deleted.')).catch(fail);
    }
  });

  route();
})();
