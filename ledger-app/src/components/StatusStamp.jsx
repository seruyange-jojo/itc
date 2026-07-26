/**
 * Renders a transaction's status as a literal ink-stamp mark rather than a
 * generic colored pill — Pending is an unfinished dashed stamp, Settled is a
 * solid confirmed stamp, Disputed is a rotated flag stamp, echoing how a
 * paper ledger would actually be annotated.
 */
export default function StatusStamp({ status }) {
  return <span className={`stamp stamp--${status.toLowerCase()}`}>{status}</span>;
}
