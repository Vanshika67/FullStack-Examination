import {
  CreditCard,
  Layers,
  Package,
  ShieldCheck,
  ShoppingCart,
  ClipboardList,
  UserCheck,
  AlertTriangle,
} from 'lucide-react';
import { formatModuleLabel } from '../constants/modulesCatalog';

const MODULE_ICONS = {
  PRODUCTS: Package,
  ACCOUNTS: UserCheck,
  CART: ShoppingCart,
  ORDERS: ClipboardList,
  CHECKOUT: CreditCard,
  ADMIN: ShieldCheck,
};

export default function ModuleCard({
  module,
  isSelected,
  selectedIds = [],
  onToggle,
}) {
  const Icon = MODULE_ICONS[module.id] || Layers;
  const dependencies = module.dependencies || [];
  const missingDeps = isSelected
    ? dependencies.filter((dep) => !selectedIds.includes(dep))
    : [];
  const hasMissingDeps = missingDeps.length > 0;

  return (
    <label
      className={`group relative flex cursor-pointer flex-col justify-between rounded-2xl border p-5 transition-all duration-150 ${
        isSelected
          ? hasMissingDeps
            ? 'border-amber-400 bg-amber-50/40 ring-2 ring-amber-400/30 shadow-sm'
            : 'border-indigo-500 bg-indigo-50/40 ring-2 ring-indigo-500/20 shadow-sm'
          : 'border-slate-200 bg-white hover:border-indigo-300 hover:shadow-sm'
      }`}
    >
      <div>
        <div className="flex items-start justify-between gap-3">
          <div className="flex items-center gap-3">
            <div
              className={`flex h-10 w-10 items-center justify-center rounded-xl transition-colors ${
                isSelected
                  ? 'bg-indigo-600 text-white'
                  : 'bg-slate-100 text-slate-600 group-hover:bg-indigo-50 group-hover:text-indigo-600'
              }`}
            >
              <Icon className="h-5 w-5" />
            </div>
            <div>
              <h3 className="text-base font-semibold text-slate-900">{module.name}</h3>
              <span className="font-mono text-[11px] font-medium text-slate-400">
                {module.id}
              </span>
            </div>
          </div>

          <div className="flex items-center gap-2">
            <span
              className={`rounded-full px-2 py-0.5 text-[11px] font-semibold ${
                isSelected
                  ? 'bg-indigo-100 text-indigo-700'
                  : 'bg-slate-100 text-slate-500'
              }`}
            >
              {isSelected ? 'Selected' : 'Optional'}
            </span>
            <input
              type="checkbox"
              checked={isSelected}
              onChange={() => onToggle(module.id)}
              aria-label={`Select ${module.name} module`}
              className="h-4 w-4 cursor-pointer rounded border-slate-300 text-indigo-600 focus:ring-indigo-500"
            />
          </div>
        </div>

        <p className="mt-3 text-sm leading-relaxed text-slate-600">
          {module.description}
        </p>
      </div>

      <div className="mt-5 border-t border-slate-100 pt-3.5">
        <p className="text-xs font-medium text-slate-500">Dependencies</p>
        {dependencies.length === 0 ? (
          <p className="mt-1 text-xs font-medium text-emerald-700">
            No dependencies
          </p>
        ) : (
          <div className="mt-1.5 flex flex-wrap gap-1.5">
            {dependencies.map((depId) => {
              const satisfied = selectedIds.includes(depId);
              return (
                <span
                  key={depId}
                  className={`inline-flex items-center gap-1 rounded-md border px-2 py-0.5 text-xs font-medium ${
                    isSelected && !satisfied
                      ? 'border-rose-200 bg-rose-50 text-rose-700'
                      : satisfied
                        ? 'border-emerald-200 bg-emerald-50 text-emerald-700'
                        : 'border-slate-200 bg-slate-50 text-slate-600'
                  }`}
                >
                  {isSelected && !satisfied && (
                    <AlertTriangle className="h-3 w-3 text-rose-500" />
                  )}
                  {formatModuleLabel(depId)}
                </span>
              );
            })}
          </div>
        )}
      </div>
    </label>
  );
}
