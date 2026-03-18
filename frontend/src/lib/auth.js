import { UserManager, WebStorageStateStore } from 'oidc-client-ts';

const AUTH_UPDATED_EVENT = 'auth:updated';
let userManager;

function trimTrailingSlash(value) {
  return value.replace(/\/+$/, '');
}

function buildRedirectUri(path = '') {
  return new URL(`${import.meta.env.BASE_URL}${path}`, window.location.origin).toString();
}

function getOidcConfig() {
  const authority = import.meta.env.VITE_OIDC_AUTHORITY || 'http://localhost:9090/realms/person-app';
  const clientId = import.meta.env.VITE_OIDC_CLIENT_ID || 'person-frontend';
  const scope = import.meta.env.VITE_OIDC_SCOPE || 'openid profile email';

  return {
    authority: trimTrailingSlash(authority),
    client_id: clientId,
    redirect_uri: buildRedirectUri('auth/callback'),
    post_logout_redirect_uri: buildRedirectUri(),
    response_type: 'code',
    scope,
    userStore: new WebStorageStateStore({ store: window.localStorage }),
    automaticSilentRenew: true
  };
}

export function getUserManager() {
  if (!userManager) {
    userManager = new UserManager(getOidcConfig());
  }

  return userManager;
}

export async function getCurrentUser() {
  return getUserManager().getUser();
}

export async function login() {
  return getUserManager().signinRedirect();
}

export async function completeLogin() {
  const user = await getUserManager().signinRedirectCallback();
  window.dispatchEvent(new Event(AUTH_UPDATED_EVENT));
  return user;
}

export async function logout() {
  await getUserManager().signoutRedirect();
}

export function onAuthUpdated(callback) {
  window.addEventListener(AUTH_UPDATED_EVENT, callback);

  return () => window.removeEventListener(AUTH_UPDATED_EVENT, callback);
}
