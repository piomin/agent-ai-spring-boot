import { describe, expect, it, vi } from 'vitest';
import { createPersonApi } from '../src/services/personApi';

describe('personApi', () => {
  it('lists persons with a bearer token', async () => {
    const fetchImpl = vi.fn().mockResolvedValue({
      ok: true,
      status: 200,
      text: async () => JSON.stringify([{ id: 1, firstName: 'Jane', lastName: 'Doe' }])
    });
    const api = createPersonApi({ apiBaseUrl: '/api/v1', fetchImpl });

    const persons = await api.listPersons('token-123');

    expect(persons).toHaveLength(1);
    expect(fetchImpl).toHaveBeenCalledWith(
      '/api/v1/persons',
      expect.objectContaining({
        headers: expect.objectContaining({
          Authorization: 'Bearer token-123'
        })
      })
    );
  });

  it('surfaces API validation errors from create', async () => {
    const fetchImpl = vi.fn().mockResolvedValue({
      ok: false,
      status: 400,
      text: async () => JSON.stringify({ message: 'Email already exists' })
    });
    const api = createPersonApi({ apiBaseUrl: '/api/v1', fetchImpl });

    await expect(
      api.createPerson('token-123', {
        firstName: 'Jane',
        lastName: 'Doe',
        email: 'jane@example.com'
      })
    ).rejects.toThrow('Email already exists');
  });
});
