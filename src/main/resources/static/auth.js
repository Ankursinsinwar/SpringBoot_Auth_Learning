// Learning demo: sessionStorage clears on tab/session close, not server-side revocation.
const $ = id => document.getElementById(id);
const tokenKey = 'auth_learning_token';
const routes = {ADMIN:'/admin/dashboard', EDITOR:'/editor/dashboard', CLIENT:'/client/dashboard'};
const message = text => { if ($('message')) $('message').textContent = text; };
const clearAndLogin = () => {sessionStorage.removeItem(tokenKey); location.replace('/login.html');};
async function api(url, options={}) {
  const response = await fetch(url, options);
  const text = await response.text();
  if (!response.ok) throw new Error(response.status === 401 ? 'Invalid credentials or expired session' : (text && text.length < 180 ? text : `Request failed (${response.status})`));
  return text;
}
function decodePayload(token) {
  const part = token.split('.')[1];
  if (!part) throw new Error('Invalid token');
  const base64 = part.replace(/-/g,'+').replace(/_/g,'/');
  return JSON.parse(atob(base64.padEnd(Math.ceil(base64.length/4)*4,'=')));
}
if ($('signupForm')) $('signupForm').addEventListener('submit', async e => {
  e.preventDefault(); message('Creating account...');
  try {
    await api('/auth/signup',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({name:$('name').value.trim(),email:$('email').value.trim(),password:$('password').value,role:$('role').value})});
    message('Account created! Redirecting to login...');
    location.assign('/login.html');
  } catch(err) {message(err.message);}
});
if ($('loginForm')) $('loginForm').addEventListener('submit', async e => {
  e.preventDefault(); message('Logging in...');
  try {
    const token = (await api('/auth/login',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({email:$('email').value.trim(),password:$('password').value})})).trim();
    const role = decodePayload(token).role;
    if (!routes[role]) throw new Error('Unrecognized role');
    sessionStorage.setItem(tokenKey,token);
    location.assign('/dashboard.html');
  } catch(err) {message(err.message);}
});
if ($('logout')) {
  $('logout').addEventListener('click',clearAndLogin);
  (async () => {
    const token = sessionStorage.getItem(tokenKey);
    if (!token) {clearAndLogin();return;}
    try {
      // Decoded role is only a routing hint. Server validates JWT and role.
      const role = decodePayload(token).role;
      if (!routes[role]) throw new Error('Unknown role');
      const welcome = await api(routes[role],{headers:{Authorization:`Bearer ${token}`}});
      $('welcome').textContent = welcome;
      message('You are logged in.');
    } catch(err) {clearAndLogin();}
  })();
}
