import { 
  useState, 
  type FormEvent
} from 'react';
import { 
  ApiError, 
  supportOrdersApi
} from '../api/supportOrdersApi';
import {
  CATEGORIES,
  CATEGORY_LABELS,
  CHANNELS,
  CHANNEL_LABELS,
  PRIORITIES,
  PRIORITY_LABELS,
  type CreateSupportOrderRequest,
  type SupportOrderDetail,
} from '../types/supportOrder';
import {
  DESCRIPTION_MAX,
  DESCRIPTION_MIN,
  hasErrors,
  validateCreateOrder,
  type CreateOrderErrors,
} from '../validation/createOrderValidation';
import { 
  Notice, 
  type NoticeMessage
} from './Notice';

const EMPTY_FORM: CreateSupportOrderRequest = {
  externalReference: '',
  customerId: '',
  category: 'PAYMENT',
  description: '',
  channel: 'MOBILE_APP',
  priority: 'MEDIUM',
};

type Field = keyof CreateSupportOrderRequest;

export function CreateOrderForm({ onCreated }: { onCreated: (order: SupportOrderDetail) => void }) {
  const [ form, setForm ] = useState<CreateSupportOrderRequest>(EMPTY_FORM);
  const [ errors, setErrors ] = useState<CreateOrderErrors>({});
  const [ touched, setTouched ] = useState<Partial<Record<Field, boolean>>>({});
  const [ submitting, setSubmitting ] = useState(false);
  const [ notice, setNotice ] = useState<NoticeMessage | null>(null);

  const update = (
    field: Field, 
    value: string
  ) => {
    const next = { ...form, [field]: value } as CreateSupportOrderRequest;
    setForm(next);
    if (touched[field]) setErrors(validateCreateOrder(next));
  };

  const markTouched = (field: Field) => {
    setTouched((t) => ({ ...t, [field]: true }));
    setErrors(validateCreateOrder(form));
  };

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    const validation = validateCreateOrder(form);
    setErrors(validation);
    setTouched({ externalReference: true, customerId: true, description: true, category: true, channel: true, priority: true });
    if (hasErrors(validation)) {
      setNotice({ kind: 'error', text: 'Revisa los campos del formulario.' });
      return;
    }

    setSubmitting(true);
    setNotice(null);
    try {
      const created = await supportOrdersApi.create({
        ...form,
        externalReference: form.externalReference.trim(),
        customerId: form.customerId.trim(),
        description: form.description.trim(),
      });
      setForm(EMPTY_FORM);
      setTouched({});
      setErrors({});
      setNotice({ kind: 'success', text: `Orden Nro. ${created.id} creada con referencia (${created.externalReference}).` });
      onCreated(created);
    } catch (err) {
      if (err instanceof ApiError) {
        const serverErrors: CreateOrderErrors = {};
        err.fieldErrors.forEach((fe) => {
          serverErrors[fe.field as Field] = fe.message;
        });
        if (err.code === 'DUPLICATE_ACTIVE_ORDER') {
          debugger;
          serverErrors.externalReference = 'Ya existe una orden activa con esta referencia.';
        }
        setErrors(serverErrors);
        setNotice({ kind: 'error', text: err.message });
      } else {
        setNotice({ kind: 'error', text: 'Ha ocurrido un error al crear la orden.' });
      }
    } finally {
      setSubmitting(false);
    }
  };

  const fieldError = (field: Field) => (touched[field] ? errors[field] : undefined);
  const descriptionLength = form.description.trim().length;

  return (
    <section className="panel">
      <header className="panel-header">
        <h2 id="create-title">Nueva orden</h2>
        <span className="muted small">Simula el envío desde la app móvil</span>
      </header>

      <form className="form" onSubmit={handleSubmit} noValidate>
        <div className="form-grid">
          <TextField
            id="externalReference"
            label="Referencia externa"
            value={form.externalReference}
            placeholder="MOB-1001"
            error={fieldError('externalReference')}
            onChange={(v) => update('externalReference', v)}
            onBlur={() => markTouched('externalReference')}
          />
          <TextField
            id="customerId"
            label="Cliente"
            value={form.customerId}
            placeholder="CUST-001"
            error={fieldError('customerId')}
            onChange={(v) => update('customerId', v)}
            onBlur={() => markTouched('customerId')}
          />
          <SelectField
            id="category"
            label="Categoría"
            value={form.category}
            options={CATEGORIES.map((c) => [c, CATEGORY_LABELS[c]])}
            error={fieldError('category')}
            onChange={(v) => update('category', v)}
          />
          <SelectField
            id="channel"
            label="Canal"
            value={form.channel}
            options={CHANNELS.map((c) => [c, CHANNEL_LABELS[c]])}
            error={fieldError('channel')}
            onChange={(v) => update('channel', v)}
          />
          <SelectField
            id="priority"
            label="Prioridad"
            value={form.priority}
            options={PRIORITIES.map((p) => [p, PRIORITY_LABELS[p]])}
            error={fieldError('priority')}
            onChange={(v) => update('priority', v)}
          />
        </div>

        <div className={`field${fieldError('description') ? ' has-error' : ''}`}>
          <label htmlFor="description">Descripción</label>
          <textarea
            id="description"
            rows={4}
            maxLength={DESCRIPTION_MAX + 50}
            value={form.description}
            placeholder="Describe la incidencia (mínimo 10 caracteres)"
            aria-invalid={!!fieldError('description')}
            onChange={(e) => update('description', e.target.value)}
            onBlur={() => markTouched('description')}
          />
          <div id="description-help" className="field-help">
            <span className="field-error">{fieldError('description')}</span>
            <span className={descriptionLength > DESCRIPTION_MAX || (descriptionLength > 0 && descriptionLength < DESCRIPTION_MIN) ? 'counter is-invalid' : 'counter'}>
              {descriptionLength}/{DESCRIPTION_MAX}
            </span>
          </div>
        </div>

        <Notice notice={notice} onClose={() => setNotice(null)} />

        <div className="form-actions">
          <button type="submit" className="btn btn-primary" disabled={submitting}>
            {submitting ? 'Creando…' : 'Crear orden'}
          </button>
        </div>
      </form>
    </section>
  );
}

interface TextFieldProps {
  id: string;
  label: string;
  value: string;
  placeholder?: string;
  error?: string;
  onChange: (value: string) => void;
  onBlur: () => void;
}

function TextField({ id, label, value, placeholder, error, onChange, onBlur }: TextFieldProps) {
  return (
    <div className={`field${error ? ' has-error' : ''}`}>
      <label htmlFor={id}>{label}</label>
      <input
        id={id}
        value={value}
        placeholder={placeholder}
        aria-invalid={!!error}
        aria-describedby={`${id}-error`}
        onChange={(e) => onChange(e.target.value)}
        onBlur={onBlur}
      />
      <span id={`${id}-error`} className="field-error">
        {error}
      </span>
    </div>
  );
}

interface SelectFieldProps {
  id: string;
  label: string;
  value: string;
  options: [string, string][];
  error?: string;
  onChange: (value: string) => void;
}

function SelectField({ id, label, value, options, error, onChange }: SelectFieldProps) {
  return (
    <div className={`field${error ? ' has-error' : ''}`}>
      <label htmlFor={id}>{label}</label>
      <select id={id} value={value} onChange={(e) => onChange(e.target.value)} aria-invalid={!!error}>
        {options.map(([val, text]) => (
          <option key={val} value={val}>
            {text}
          </option>
        ))}
      </select>
      <span className="field-error">{error}</span>
    </div>
  );
}
