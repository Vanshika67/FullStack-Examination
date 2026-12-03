import { AlertCircle, RefreshCw } from 'lucide-react';

export default function ApiErrorBanner({
  title = 'Connection Notice',
  message,
  onRetry,
  retryLabel = 'Retry',
  retrying = false,
}) {
  if (!message) return null;

  return (
    <div
      className="rounded-xl border border-rose-200 bg-rose-50/90 p-4 text-rose-900 shadow-xs"
      role="alert"
    >
      <div className="flex flex-col gap-3 sm:flex-row sm:items-start sm:justify-between">
        <div className="flex items-start gap-3">
          <AlertCircle className="mt-0.5 h-5 w-5 shrink-0 text-rose-600" />
          <div>
            <h3 className="text-sm font-semibold text-rose-900">{title}</h3>
            <p className="mt-0.5 text-sm text-rose-700">{message}</p>
          </div>
        </div>
        {onRetry && (
          <button
            type="button"
            onClick={onRetry}
            disabled={retrying}
            className="inline-flex shrink-0 items-center justify-center gap-1.5 rounded-lg border border-rose-300 bg-white px-3 py-1.5 text-xs font-semibold text-rose-700 transition hover:bg-rose-100 disabled:opacity-60"
          >
            <RefreshCw className={`h-3.5 w-3.5 ${retrying ? 'animate-spin' : ''}`} />
            {retrying ? 'Retrying...' : retryLabel}
          </button>
        )}
      </div>
    </div>
  );
}
