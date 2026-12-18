import type { CreateSupportOrderRequest } from '../types/supportOrder';

export type CreateOrderErrors = Partial<Record<keyof CreateSupportOrderRequest, string>>;

export const DESCRIPTION_MIN = 10;
export const DESCRIPTION_MAX = 500;
export const ID_MAX = 64;

export function validateCreateOrder(form: CreateSupportOrderRequest): CreateOrderErrors {
  const errors: CreateOrderErrors = {};

  const reference = form.externalReference.trim();
  if (!reference) errors.externalReference = 'La referencia externa es obligatoria.';
  else if (reference.length > ID_MAX) errors.externalReference = `Máximo ${ID_MAX} caracteres.`;

  const customer = form.customerId.trim();
  if (!customer) errors.customerId = 'El identificador de cliente es obligatorio.';
  else if (customer.length > ID_MAX) errors.customerId = `Máximo ${ID_MAX} caracteres.`;

  if (!form.category) errors.category = 'Selecciona una categoría.';
  if (!form.channel) errors.channel = 'Selecciona un canal.';
  if (!form.priority) errors.priority = 'Selecciona una prioridad.';

  const description = form.description.trim();
  if (!description) errors.description = 'La descripción es obligatoria.';
  else if (description.length < DESCRIPTION_MIN || description.length > DESCRIPTION_MAX) {
    errors.description = `La descripción debe tener entre ${DESCRIPTION_MIN} y ${DESCRIPTION_MAX} caracteres.`;
  }

  return errors;
}

export function hasErrors(errors: CreateOrderErrors): boolean {
  return Object.keys(errors).length > 0;
}
