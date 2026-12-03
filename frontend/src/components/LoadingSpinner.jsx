import { Loader2 } from 'lucide-react';

export default function LoadingSpinner({ label = 'Loading...', size = 'md' }) {
  const iconSize = size === 'sm' ? 'h-4 w-4' : size === 'lg' ? 'h-7 w-7' : 'h-5 w-5';

  return (
    <div className="flex items-center justify-center gap-2.5 py-6 text-slate-600" role="status">
      <Loader2 className={`${iconSize} animate-spin text-indigo-600`} />
      <span className="text-sm font-medium">{label}</span>
    </div>
  );
}
