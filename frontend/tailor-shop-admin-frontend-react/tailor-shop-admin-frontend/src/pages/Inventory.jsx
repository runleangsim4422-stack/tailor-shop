import { useEffect, useState } from 'react';
import { ArrowDownToLine, ArrowUpFromLine, ClipboardList, RefreshCw, SlidersHorizontal } from 'lucide-react';
import api, { getErrorMessage, unwrap } from '../lib/api';
import { dateLabel } from '../utils/format';

function listRows(response) { const value = unwrap(response); return Array.isArray(value) ? value : value?.data || []; }

export default function Inventory() {
  const [products, setProducts] = useState([]);
  const [productId, setProductId] = useState('');
  const [transactions, setTransactions] = useState([]);
  const [mode, setMode] = useState('stock-in');
  const [quantity, setQuantity] = useState('1');
  const [note, setNote] = useState('');
  const [busy, setBusy] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');
  const [newQuantity, setNewQuantity] = useState('');

  useEffect(() => { api.get('/api/v1/products', { params: { page: 0, size: 200 } }).then(({ data }) => { const rows = listRows(data); setProducts(rows); if (rows[0]) setProductId(String(rows[0].id)); }).catch((err) => setError(getErrorMessage(err))).finally(() => setBusy(false)); }, []);

  async function loadTransactions(id = productId) {
    if (!id) { setTransactions([]); return; }
    try { const { data } = await api.get(`/inventory/product/${id}`); setTransactions(listRows(data)); }
    catch (err) { setError(getErrorMessage(err)); setTransactions([]); }
  }
  useEffect(() => { loadTransactions(); }, [productId]);

  async function submit(event) {
    event.preventDefault(); if (!productId) return;
    setSaving(true); setError(''); setNotice('');
    let endpoint = `/inventory/${mode}`;
    let payload;
    if (mode === 'adjust') payload = { productId: Number(productId), newQuantity: Number(newQuantity), reason: note };
    else payload = { productId: Number(productId), quantity: Number(quantity), note };
    try { await api.post(endpoint, payload); setNotice('Inventory transaction saved.'); setQuantity('1'); setNewQuantity(''); setNote(''); await loadTransactions(); const { data } = await api.get('/api/v1/products', { params: { page: 0, size: 200 } }); setProducts(listRows(data)); }
    catch (err) { setError(getErrorMessage(err)); }
    finally { setSaving(false); }
  }

  const currentProduct = products.find((product) => String(product.id) === productId);
  return <div className="content-stack">
    <div className="page-heading-row"><div><div className="eyebrow">STOCK MANAGEMENT</div><h1>Stock control</h1><p>Receive, issue and reconcile finished-goods inventory.</p></div><div className="inventory-status-chip"><span /> Live inventory</div></div>
    {error && <div className="inline-error"><span>{error}</span><button onClick={() => setError('')}>×</button></div>}{notice && <div className="inline-notice"><span>{notice}</span><button onClick={() => setNotice('')}>×</button></div>}
    <div className="inventory-grid"><section className="panel stock-action-panel"><div className="panel-heading"><div><div className="eyebrow">NEW TRANSACTION</div><h2>Adjust stock</h2></div><span className="panel-icon"><SlidersHorizontal size={18} /></span></div>
      <form className="stock-form" onSubmit={submit}><label className="form-field"><span>Select product</span><select value={productId} onChange={(event) => setProductId(event.target.value)} disabled={busy}><option value="">Choose a product</option>{products.map((product) => <option key={product.id} value={product.id}>{product.name} · {product.productCode}</option>)}</select></label>
        {currentProduct && <div className="stock-current-box"><div><small>Current stock</small><strong>{currentProduct.quantity} <span>units</span></strong></div><div><small>Minimum level</small><strong>{currentProduct.minimumStock ?? 0} <span>units</span></strong></div></div>}
        <div className="transaction-tabs"><button type="button" className={mode === 'stock-in' ? 'selected' : ''} onClick={() => setMode('stock-in')}><ArrowDownToLine size={15} /> Stock in</button><button type="button" className={mode === 'stock-out' ? 'selected' : ''} onClick={() => setMode('stock-out')}><ArrowUpFromLine size={15} /> Stock out</button><button type="button" className={mode === 'adjust' ? 'selected' : ''} onClick={() => setMode('adjust')}><RefreshCw size={15} /> Adjust</button></div>
        {mode === 'adjust' ? <label className="form-field"><span>New total quantity</span><input type="number" min="0" value={newQuantity} onChange={(event) => setNewQuantity(event.target.value)} required /></label> : <label className="form-field"><span>Quantity</span><input type="number" min="1" value={quantity} onChange={(event) => setQuantity(event.target.value)} required /></label>}
        <label className="form-field"><span>{mode === 'adjust' ? 'Reason' : 'Note'} <small>Optional</small></span><textarea rows="3" value={note} onChange={(event) => setNote(event.target.value)} placeholder="Add a note for this transaction..." /></label>
        <button className="primary-button stock-submit" type="submit" disabled={saving || !productId}>{saving ? 'Saving transaction...' : 'Save transaction'}</button>
      </form>
    </section>
    <section className="panel transaction-panel"><div className="panel-heading"><div><div className="eyebrow">MOVEMENT HISTORY</div><h2>Recent transactions</h2></div><span className="panel-icon"><ClipboardList size={18} /></span></div><div className="transaction-list">{transactions.length ? transactions.slice().reverse().slice(0, 12).map((item, index) => <div className="transaction-row" key={item.id || index}><div className={`transaction-icon ${String(item.type || item.transactionType || '').includes('IN') ? 'transaction-in' : 'transaction-out'}`}>{String(item.type || item.transactionType || '').includes('IN') ? <ArrowDownToLine size={16} /> : <ArrowUpFromLine size={16} />}</div><div className="transaction-main"><strong>{String(item.type || item.transactionType || 'STOCK MOVEMENT').replaceAll('_',' ')}</strong><span>{item.note || item.reason || `Product #${item.productId}`}</span><small>{dateLabel(item.createdAt || item.transactionDate, true)}</small></div><strong className="transaction-quantity">{item.quantity ?? item.changeQuantity ?? '—'}</strong></div>) : <div className="panel-empty"><ClipboardList size={20} /><strong>No movement history</strong><span>Select a product to review its stock transactions.</span></div>}</div></section></div>
  </div>;
}
