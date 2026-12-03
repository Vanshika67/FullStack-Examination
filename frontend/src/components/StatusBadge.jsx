import { CheckCircle2, Clock, Loader2, XCircle } from 'lucide-react';

export function isBuildCompleted(status) {
  return ['COMPLETED', 'READY', 'DONE', 'SUCCESS', 'GENERATED'].includes(
    String(status || '').toUpperCase()
  );
}

export function isBuildGenerating(status) {
  return ['GENERATING', 'IN_PROGRESS', 'PROCESSING', 'RUNNING'].includes(
    String(status || '').toUpperCase()
  );
}

function isBuildFailed(status) {
  return ['FAILED', 'ERROR'].includes(String(status || '').toUpperCase());
}

export default function StatusBadge({ status }) {
  const normalized = String(status || 'CREATED').toUpperCase();

  if (isBuildCompleted(normalized)) {
    return (
      <span className="inline-flex items-center gap-1.5 rounded-full border border-emerald-200 bg-emerald-50 px-2.5 py-0.5 text-xs font-semibold text-emerald-700">
        <CheckCircle2 className="h-3.5 w-3.5" />
        {normalized}
      </span>
    );
  }

  if (isBuildGenerating(normalized)) {
    return (
      <span className="inline-flex items-center gap-1.5 rounded-full border border-indigo-200 bg-indigo-50 px-2.5 py-0.5 text-xs font-semibold text-indigo-700">
        <Loader2 className="h-3.5 w-3.5 animate-spin" />
        {normalized}
      </span>
    );
  }

  if (isBuildFailed(normalized)) {
    return (
      <span className="inline-flex items-center gap-1.5 rounded-full border border-rose-200 bg-rose-50 px-2.5 py-0.5 text-xs font-semibold text-rose-700">
        <XCircle className="h-3.5 w-3.5" />
        {normalized}
      </span>
    );
  }

  return (
    <span className="inline-flex items-center gap-1.5 rounded-full border border-amber-200 bg-amber-50 px-2.5 py-0.5 text-xs font-semibold text-amber-800">
      <Clock className="h-3.5 w-3.5" />
      {normalized}
    </span>
  );
}
