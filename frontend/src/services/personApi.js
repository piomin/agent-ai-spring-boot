function resolveErrorMessage(payload, response) {
  if (payload && typeof payload === 'object') {
    if (typeof payload.detail === 'string') {
      return payload.detail;
    }

    if (typeof payload.message === 'string') {
      return payload.message;
    }

    if (Array.isArray(payload.errors) && payload.errors.length > 0) {
      return payload.errors.join(', ');
    }
  }

  return `Request failed with status ${response.status}.`;
}

async function requestJson(fetchImpl, url, options) {
  const response = await fetchImpl(url, options);
  const rawBody = await response.text();
  let payload = null;

  if (rawBody) {
    try {
      payload = JSON.parse(rawBody);
    } catch {
      payload = { message: rawBody };
    }
  }

  if (!response.ok) {
    throw new Error(resolveErrorMessage(payload, response));
  }

  return payload;
}

export function createPersonApi({
  fetchImpl = fetch,
  apiBaseUrl = import.meta.env.VITE_API_BASE_URL || '/api/v1'
} = {}) {
  const baseUrl = `${apiBaseUrl.replace(/\/$/, '')}/persons`;

  function withAuth(accessToken, extras = {}) {
    return {
      ...extras,
      headers: {
        Accept: 'application/json',
        Authorization: `Bearer ${accessToken}`,
        ...extras.headers
      }
    };
  }

  return {
    async listPersons(accessToken) {
      return requestJson(fetchImpl, baseUrl, withAuth(accessToken));
    },
    async createPerson(accessToken, payload) {
      return requestJson(
        fetchImpl,
        baseUrl,
        withAuth(accessToken, {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify(payload)
        })
      );
    }
  };
}

export const personApi = createPersonApi();
