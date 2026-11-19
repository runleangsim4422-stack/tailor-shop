import { useEffect, useState } from 'react';
import { BarChart3, Download, FileText, TrendingUp, Wallet } from 'lucide-react';
import api, { getErrorMessage, unwrap } from '../lib/api';
import { dateLabel, money } from '../utils/format';

const reportTypes = [
  { key: 'sales', title: 'Sales report', endpoint: '/api/v1/reports/sales', description: 'Sales transactions by date', columns: [['invoiceNumber','Invoice'],['customerName','Customer'],['total','Total'],['createdAt','Date']] },
  { key: 'revenue', title: 'Revenue report', endpoint: '/api/v1/reports/revenue', description: 'Revenue, cost and profit breakdown', columns: [['date','Date'],['revenue','Revenue'],['cost','Cost'],['profit','Profit']] },
  { key: 'expenses', title: 'Expense report', endpoint: '/api/v1/reports/expenses', description: 'Recorded operating expenses', columns: [['expenseNumber','Expense'],['category','Category'],['amount','Amount'],['expenseDate','Date']] },
  { key: 'profit', title: 'Profit report', endpoint: '/api/v1/reports/profit', description: 'Net profit over time', columns: [['date','Date'],['revenue','Revenue'],['expenses','Expenses'],['netProfit','Net profit']] },
  { key: 'tailoring', title: 'Tailoring report', endpoint: '/api/v1/reports/tailoring', description: 'Order status and delivery overview', columns: [['orderNumber','Order'],['customerName','Customer'],['status','Status'],['totalPrice','Total'],['deadline','Due date']] },
  { key: 'inventory', title: 'Inventory report', endpoint: '/api/v1/reports/inventory', description: 'Current product stock levels', columns: [['productCode','SKU'],['name','Product'],['quantity','Stock'],['minimumStock','Minimum'],['lowStock','Alert']] }
];

function rowsFrom(payload) { const value = unwrap(payload); return Array.isArray(value) ? value : value?.data || []; }
function valueFor(value, key) {
  if (value === null || value === undefined || value === '') return '—';
  if (['revenue','cost','profit','expenses','netProfit','total','amount','totalPrice'].includes(key)) return money(value);
  if (['date','createdAt','expenseDate','deadline'].includes(key)) return dateLabel(value);
  if (typeof value === 'boolean') return value ? 'Yes' : 'No';
  return String(value).replaceAll('_',' ');
}

export default function Reports() {
  const [dateFrom, setDateFrom] = useState('');
  const [dateTo, setDateTo] = useState('');
  const [data, setData] = useState({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [active, setActive] = useState('sales');

  async function load() {
    setLoading(true); setError('');
    const settled = await Promise.allSettled(reportTypes.map(async (report) => {
      const params = report.key === 'inventory' ? {} : { ...(dateFrom ? { dateFrom } : {}), ...(dateTo ? { dateTo } : {}) };
      const { data: payload } = await api.get(report.endpoint, { params });
      return [report.key, rowsFrom(payload)];
    }));
    const next = {}; const failures = [];
    settled.forEach((result, index) => { if (result.status === 'fulfilled') next[result.value[0]] = result.value[1]; else failures.push(`${reportTypes[index].title}: ${getErrorMessage(result.reason)}`); });
    setData(next); if (failures.length) setError(failures.join(' · ')); setLoading(false);
  }
  useEffect(() => { load(); }, []);

  const current = reportTypes.find((report) => report.key === active) || reportTypes[0];
  const rows = data[active] || [];
  function exportCsv() {
    const header = current.columns.map((column) => column[1]);
    const body = rows.map((row) => current.columns.map(([key]) => String(row[key] ?? '').replaceAll('"','""')));
    const csv = [header, ...body].map((line) => line.map((cell) => `"${cell}"`).join(',')).join('\n');
    const url = URL.createObjectURL(new Blob([csv], { type: 'text/csv;charset=utf-8;' }));
    const anchor = document.createElement('a'); anchor.href = url; anchor.download = `${active}-report.csv`; anchor.click(); URL.revokeObjectURL(url);
  }

  return <div className="content-stack"><div className="page-heading-row"><div><div className="eyebrow">BUSINESS INSIGHTS</div><h1>Reports</h1><p>Understand your sales, profitability, tailoring work and stock position.</p></div><button className="secondary-button" onClick={load}><TrendingUp size={16} /> Refresh reports</button></div>
    {error && <div className="inline-error"><span>{error}</span><button onClick={() => setError('')}>×</button></div>}
    <section className="panel report-controls"><div><div className="eyebrow">REPORT PERIOD</div><h2>Choose a date range</h2><p>Inventory reports always show current stock.</p></div><div className="date-range-inputs"><label className="form-field"><span>From</span><input type="date" value={dateFrom} onChange={(event) => setDateFrom(event.target.value)} /></label><label className="form-field"><span>To</span><input type="date" value={dateTo} onChange={(event) => setDateTo(event.target.value)} /></label><button className="primary-button" onClick={load}>Apply range</button></div></section>
    <div className="report-tab-grid">{reportTypes.map((report, index) => { const Icon = [BarChart3, TrendingUp, Wallet, FileText, FileText, BarChart3][index]; return <button key={report.key} className={`report-tab ${active === report.key ? 'active' : ''}`} onClick={() => setActive(report.key)}><span className="report-tab-icon"><Icon size={17} /></span><span><strong>{report.title}</strong><small>{report.description}</small></span></button>; })}</div>
    <section className="panel report-table-panel"><div className="table-toolbar"><div className="table-toolbar-title"><div><h2>{current.title}</h2><p>{current.description}</p></div><span className="count-chip">{rows.length}</span></div><button className="secondary-button" onClick={exportCsv} disabled={!rows.length}><Download size={15} /> Export CSV</button></div>
      <div className="table-scroll"><table className="data-table"><thead><tr>{current.columns.map(([,label]) => <th key={label}>{label}</th>)}</tr></thead><tbody>{loading ? <tr><td colSpan={current.columns.length}><div className="table-state"><span className="spinner" /> Loading report...</div></td></tr> : rows.length ? rows.map((row,index) => <tr key={row.id || row.invoiceNumber || row.orderNumber || row.date || index}>{current.columns.map(([key]) => <td key={key}>{valueFor(row[key], key)}</td>)}</tr>) : <tr><td colSpan={current.columns.length}><div className="empty-state"><FileText size={21} /><strong>No report data</strong><span>There are no records for the selected period.</span></div></td></tr>}</tbody></table></div>
    </section>
  </div>;
}
