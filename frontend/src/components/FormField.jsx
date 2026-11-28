// Etiket + girdi + alan hatası; input, textarea ve select için ortak
export default function FormField({ name, label, error, as = 'input', children, ...props }) {
  const Tag = as
  const className = `${as === 'select' ? 'form-select' : 'form-control'} ${error ? 'is-invalid' : ''}`

  return (
    <div className="mb-3">
      <label htmlFor={name} className="form-label">{label}</label>
      <Tag id={name} name={name} className={className} {...props}>
        {children}
      </Tag>
      <div className="invalid-feedback">{error}</div>
    </div>
  )
}
