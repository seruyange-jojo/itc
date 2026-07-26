import StatusStamp from './StatusStamp.jsx';

const currency = new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' });
const dateFmt = new Intl.DateTimeFormat('en-US', { month: 'long', day: 'numeric', year: 'numeric' });

export default function DetailPanel({ transaction, onClose, onDispute }) {
  if (!transaction) return null;

  const canDispute = transaction.status !== 'Disputed';

  return (
    <>
      <div className="scrim" onClick={onClose} />
      <aside className="detail-panel" role="dialog" aria-label="Transaction details">
        <button className="detail-panel__close" onClick={onClose} aria-label="Close details">
          ×
        </button>

        <p className="detail-panel__eyebrow">Transaction record</p>
        <h2 className="detail-panel__title">{transaction.description}</h2>
        <p className={`detail-panel__amount ${transaction.amount >= 0 ? 'amount--credit' : 'amount--debit'}`}>
          {transaction.amount >= 0 ? '+' : ''}
          {currency.format(transaction.amount)}
        </p>

        <div className="detail-panel__stamp-row">
          <StatusStamp status={transaction.status} />
        </div>

        <dl className="detail-panel__meta">
          <div>
            <dt>Date</dt>
            <dd>{dateFmt.format(new Date(transaction.date))}</dd>
          </div>
          <div>
            <dt>Merchant</dt>
            <dd>{transaction.merchant}</dd>
          </div>
          <div>
            <dt>Category</dt>
            <dd>{transaction.category}</dd>
          </div>
          <div>
            <dt>Card ending</dt>
            <dd>{transaction.cardLast4}</dd>
          </div>
          <div>
            <dt>Location</dt>
            <dd>{transaction.location}</dd>
          </div>
          <div>
            <dt>Reference ID</dt>
            <dd>{transaction.referenceId}</dd>
          </div>
          {transaction.notes && (
            <div>
              <dt>Notes</dt>
              <dd>{transaction.notes}</dd>
            </div>
          )}
        </dl>

        <button
          className="dispute-button"
          disabled={!canDispute}
          onClick={() => onDispute(transaction.id)}
        >
          {canDispute ? 'Dispute charge' : 'Charge already disputed'}
        </button>
      </aside>
    </>
  );
}
