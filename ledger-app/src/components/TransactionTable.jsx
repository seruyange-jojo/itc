import StatusStamp from './StatusStamp.jsx';

const currency = new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' });
const dateFmt = new Intl.DateTimeFormat('en-US', { month: 'short', day: '2-digit' });

export default function TransactionTable({ transactions, selectedId, onSelect }) {
  if (transactions.length === 0) {
    return (
      <div className="empty-state">
        <p>No transactions match your filters.</p>
        <span>Try a different category, or turn off "Hide pending".</span>
      </div>
    );
  }

  return (
    <table className="ledger-table">
      <thead>
        <tr>
          <th scope="col">Date</th>
          <th scope="col">Description</th>
          <th scope="col">Category</th>
          <th scope="col" className="align-right">Amount</th>
          <th scope="col">Status</th>
        </tr>
      </thead>
      <tbody>
        {transactions.map((t) => (
          <tr
            key={t.id}
            className={`ledger-row ledger-row--${t.status.toLowerCase()} ${selectedId === t.id ? 'ledger-row--selected' : ''}`}
            onClick={() => onSelect(t.id)}
            tabIndex={0}
            onKeyDown={(e) => (e.key === 'Enter' || e.key === ' ') && onSelect(t.id)}
          >
            <td className="mono">{dateFmt.format(new Date(t.date))}</td>
            <td>
              <div className="ledger-row__desc">{t.description}</div>
              <div className="ledger-row__merchant">{t.merchant}</div>
            </td>
            <td>
              <span className="category-label">{t.category}</span>
            </td>
            <td className={`mono align-right amount ${t.amount >= 0 ? 'amount--credit' : 'amount--debit'}`}>
              {t.amount >= 0 ? '+' : ''}
              {currency.format(t.amount)}
            </td>
            <td>
              <StatusStamp status={t.status} />
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}
