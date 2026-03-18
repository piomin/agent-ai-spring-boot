import { mount } from '@vue/test-utils';
import { describe, expect, it } from 'vitest';
import PersonForm from '../src/components/PersonForm.vue';

describe('PersonForm', () => {
  it('emits a normalized person payload', async () => {
    const wrapper = mount(PersonForm);

    await wrapper.get('input[name="firstName"]').setValue(' Jane ');
    await wrapper.get('input[name="lastName"]').setValue(' Doe ');
    await wrapper.get('input[name="email"]').setValue(' jane@example.com ');
    await wrapper.get('input[name="phoneNumber"]').setValue(' 123 ');
    await wrapper.get('input[name="birthDate"]').setValue('1990-01-01');
    await wrapper.get('input[name="city"]').setValue(' Warsaw ');
    await wrapper.get('input[name="country"]').setValue(' Poland ');
    await wrapper.get('form').trigger('submit.prevent');

    expect(wrapper.emitted('submit-person')).toEqual([
      [
        {
          firstName: 'Jane',
          lastName: 'Doe',
          email: 'jane@example.com',
          phoneNumber: '123',
          birthDate: '1990-01-01',
          city: 'Warsaw',
          country: 'Poland'
        }
      ]
    ]);
  });

  it('blocks submission when required fields are missing', async () => {
    const wrapper = mount(PersonForm);

    await wrapper.get('form').trigger('submit.prevent');

    expect(wrapper.emitted('submit-person')).toBeUndefined();
    expect(wrapper.text()).toContain(
      'First name, last name, email, phone number, birth date, city, and country are required.'
    );
  });
});
