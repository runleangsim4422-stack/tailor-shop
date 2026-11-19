import { useEffect, useMemo, useState } from 'react';
import { Check, Minus, Plus, Search, ShoppingBag, Trash2, UserRound } from 'lucide-react';
import api, { getErrorMessage, unwrap } from '../lib/api';
import { money } from '../utils/format';

function getRows(payload) { const data = unwrap(payload); return Array.isArray(data) ? data : data?.data || []; }

export default function Sales() {
  const [products, setProducts] = useState([]);
  const [customers, setCustomers] = useState([]);
  const [cart, setCart] = useState([]);
  const [customerId, setCustomerId] = useState('');
  const [discount, setDiscount] = useState('0');
  const [tax, setTax] = useState('0');
  const [paid, setPaid] = useState('0');
  const [search, setSearch] = useState('');
  const [busy, setBusy] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => {
    Promise.all([
      api.get('/api/v1/products', { params: { page: 0, size: 100 } }).then(({ data }) => setProducts(getRows(data))),
      api.get('/api/v1/customers', { params: { page: 0, size: 100 } }).then(({ data }) => setCustomers(getRows(data)))
    ]).catch((err) => setError(getErrorMessage(err))).finally(() => setBusy(false));
  }, []);

  const filteredProducts = products.filter((product) => `${product.name} ${product.productCode || ''}`.toLowerCase().includes(search.toLowerCase()));
  const subtotal = cart.reduce((sum, item) => sum + item.quantity * item.unitPrice, 0);
  const total = Math.max(0, subtotal - Number(discount || 0) + Number(tax || 0));
  const remaining = Math.max(0, total - Number(paid || 0));

  function addProduct(product) {
    if (Number(product.quantity || 0) < 1) { setError(`${product.name} is out of stock.`); return; }
    setCart((current) => {
      const found = current.find((line) => line.productId === product.id);
      if (found) return current.map((line) => line.productId === product.id ? { ...line, quantity: Math.min(line.quantity + 1, Number(product.quantity || 0)) } : line);
      return [...current, { productId: product.id, productName: product.name, quantity: 1, unitPrice: Number(product.sellingPrice || 0), discount: 0 }];
    }); setError('');
  }

  function updateQuantity(productId, quantity) {
    const product = products.find((item) => item.id === productId);
    setCart((current) => current.map((line) => line.productId === productId ? { ...line, quantity: Math.max(1, Math.min(Number(quantity || 1), Number(product?.quantity || 999999))) } : line));
  }

  async function completeSale() {
    if (!cart.length) { setError('Add at least one product before recording the sale.'); return; }
    if (Number(paid) > total) { setError('Paid amount cannot be greater than the total.'); return; }
    setSaving(true); setError(''); setSuccess('');
    const payload = {
      customerId: customerId ? Number(customerId) : null,
      subtotal,
      discount: Number(discount || 0),
      tax: Number(tax || 0),
      total,
      paidAmount: Number(paid || 0),
      remainingAmount: remaining,
      saleStatus: 'COMPLETED',
      items: cart.map((line) => ({ productId: line.productId, quantity: line.quantity, unitPrice: line.unitPrice, discount: line.discount, subtotal: line.quantity * line.unitPrice - line.discount }))
    };
    try {
      const response = await api.post('/api/v1/sales', payload);
      const sale = unwrap(response.data);
      setSuccess(`Sale ${sale?.invoiceNumber || ''} recorded successfully.`);
      setCart([]); setCustomerId(''); setDiscount('0'); setTax('0'); setPaid('0');
      const refreshed = await api.get('/api/v1/products', { params: { page: 0, size: 100 } }); setProducts(getRows(refreshed.data));
    } catch (err) { setError(getErrorMessage(err)); }
    finally { setSaving(false); }
  }

  return <div className="content-stack">
    <div className="page-heading-row"><div><div className="eyebrow">CHECKOUT</div><h1>Point of sale</h1><p>Create a sale and let the backend update the stock and payment records.</p></div><div className="pos-live-badge"><span /> POS ready</div></div>
    {error && <div className="inline-error"><span>{error}</span><button onClick={() => setError('')}>×</button></div>}{success && <div className="inline-notice"><span>{success}</span><button onClick={() => setSuccess('')}>×</button></div>}
    <div className="pos-layout">
      <section className="panel product-picker"><div className="table-toolbar"><div className="table-toolbar-title"><h2>Select products</h2><span className="count-chip">{products.length}</span></div><label className="search-field"><Search size={16} /><input value={search} onChange={(event) => setSearch(event.target.value)} placeholder="Find a product..." /></label></div>
        {busy ? <div className="table-state"><span className="spinner" /> Loading products...</div> : <div className="product-grid">{filteredProducts.map((product) => <button className="pos-product-card" key={product.id} onClick={() => addProduct(product)} disabled={product.status && product.status !== 'ACTIVE'}><div className="product-swatch"><ShoppingBag size={22} /></div><div className="pos-product-name">{product.name}</div><div className="pos-product-meta">{product.productCode || `#${product.id}`} · {product.quantity} in stock</div><div className="pos-product-bottom"><strong>{money(product.sellingPrice)}</strong><span><Plus size={14} /></span></div></button>)}</div>}
        {!busy && filteredProducts.length === 0 && <div className="empty-state"><strong>No products found</strong><span>Try searching another product name.</span></div>}
      </section>
      <section className="panel cart-panel"><div className="cart-header"><div><div className="eyebrow">CURRENT TRANSACTION</div><h2>Order summary</h2></div><span className="cart-count">{cart.reduce((sum, item) => sum + item.quantity, 0)} items</span></div>
        <label className="form-field customer-select-field"><span><UserRound size={14} /> Customer <small>Optional</small></span><select value={customerId} onChange={(event) => setCustomerId(event.target.value)}><option value="">Walk-in customer</option>{customers.map((customer) => <option key={customer.id} value={customer.id}>{customer.name} · {customer.phone}</option>)}</select></label>
        <div className="cart-lines">{cart.length ? cart.map((line) => <div className="cart-line" key={line.productId}><div className="cart-product-icon"><ShoppingBag size={17} /></div><div className="cart-product-details"><strong>{line.productName}</strong><span>{money(line.unitPrice)} each</span><div className="quantity-stepper"><button onClick={() => updateQuantity(line.productId, line.quantity - 1)}><Minus size={12} /></button><span>{line.quantity}</span><button onClick={() => updateQuantity(line.productId, line.quantity + 1)}><Plus size={12} /></button></div></div><div className="cart-line-total"><strong>{money(line.quantity * line.unitPrice)}</strong><button className="remove-line" onClick={() => setCart((current) => current.filter((item) => item.productId !== line.productId))} aria-label={`Remove ${line.productName}`}><Trash2 size={14} /></button></div></div>) : <div className="cart-empty"><div><ShoppingBag size={23} /></div><strong>Your cart is empty</strong><span>Choose a product to add it to this sale.</span></div>}</div>
        <div className="cart-calculations"><div><span>Subtotal</span><strong>{money(subtotal)}</strong></div><label><span>Discount</span><input type="number" min="0" step="any" value={discount} onChange={(event) => setDiscount(event.target.value)} /></label><label><span>Tax</span><input type="number" min="0" step="any" value={tax} onChange={(event) => setTax(event.target.value)} /></label><label><span>Paid now</span><input type="number" min="0" step="any" value={paid} onChange={(event) => setPaid(event.target.value)} /></label><div className="cart-total"><span>Total due</span><strong>{money(total)}</strong></div><div className="cart-remaining"><span>Remaining balance</span><strong>{money(remaining)}</strong></div></div>
        <button className="primary-button checkout-button" onClick={completeSale} disabled={saving || !cart.length}>{saving ? 'Recording sale...' : <><Check size={17} /> Complete sale</>}</button><p className="checkout-footnote">Stock deduction and sale invoice are handled by the backend.</p>
      </section>
    </div>
  </div>;
}
