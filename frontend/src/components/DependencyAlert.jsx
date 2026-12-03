import { AlertTriangle, CheckCircle2, Sparkles } from 'lucide-react';
import { formatModuleLabel } from '../constants/modulesCatalog';

export default function DependencyAlert({
  validation,
  selectedCount,
  onAutoSelect,
}) {
  if (selectedCount === 0) {
    return null;
  }

  if (validation.isValid) {
    return (
      <div className="flex items-center gap-2.5 rounded-xl border border-emerald-200 bg-emerald-50/80 px-4 py-3 text-sm text-emerald-800">
        <CheckCircle2 className="h-4 w-4 shrink-0 text-emerald-600" />
        <span>
          <strong className="font-semibold">Dependencies verified.</strong> All required modules for your selection are included.
        </span>
      </div>
    );
  }

  return (
    <div
      className="rounded-xl border border-amber-300 bg-amber-50 p-4 text-amber-950 shadow-xs"
      role="alert"
    >
      <div className="flex flex-col gap-3 sm:flex-row sm:items-start sm:justify-between">
        <div className="flex items-start gap-3">
          <AlertTriangle className="mt-0.5 h-5 w-5 shrink-0 text-amber-600" />
          <div className="space-y-1.5">
            <h3 className="text-sm font-semibold text-amber-950">
              Missing Required Module Dependencies
            </h3>
            <p className="text-sm text-amber-900">
              Your current selection cannot be built until all required dependencies are included:
            </p>
            <ul className="list-disc space-y-1 pl-5 text-sm text-amber-900">
              {validation.issues.map((issue) => (
                <li key={issue.moduleId}>
                  <span className="font-semibold">{issue.moduleName}</span> requires{' '}
                  <span className="font-medium">
                    {issue.requiredIds.map(formatModuleLabel).join(', ')}
                  </span>{' '}
                  (missing:{' '}
                  <span className="font-semibold text-rose-700">
                    {issue.missingIds.map(formatModuleLabel).join(', ')}
                  </span>
                  ).
                </li>
              ))}
            </ul>
            {validation.allMissingIds.length > 0 && (
              <p className="pt-0.5 text-xs font-medium text-amber-800">
                Missing modules to resolve all dependencies:{' '}
                {validation.allMissingIds.map(formatModuleLabel).join(', ')}
              </p>
            )}
          </div>
        </div>

        {onAutoSelect && (
          <button
            type="button"
            onClick={onAutoSelect}
            className="inline-flex shrink-0 items-center justify-center gap-1.5 rounded-lg bg-indigo-600 px-3.5 py-2 text-xs font-semibold text-white shadow-xs transition hover:bg-indigo-700"
          >
            <Sparkles className="h-3.5 w-3.5" />
            Auto-Select Required Modules
          </button>
        )}
      </div>
    </div>
  );
}
