import { useState } from 'react';
import { NavLink, Outlet } from 'react-router-dom';
import {
  Boxes,
  History,
  LayoutDashboard,
  Menu,
  SlidersHorizontal,
  X,
  Blocks,
} from 'lucide-react';
import { useStoreForge } from '../context/StoreForgeContext';
import { API_BASE_URL } from '../api/storeforgeApi';

const NAV_ITEMS = [
  { to: '/', label: 'Dashboard', icon: LayoutDashboard, end: true },
  { to: '/modules', label: 'Module Selection', icon: Blocks },
  { to: '/configure', label: 'Project Config', icon: SlidersHorizontal },
  { to: '/history', label: 'Build History', icon: History },
];

export default function Layout() {
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const { selectedModules, isUsingFallbackCatalog, modulesLoading } = useStoreForge();

  const renderNavLinks = (onNavigate) =>
    NAV_ITEMS.map(({ to, label, icon: Icon, end }) => (
      <NavLink
        key={to}
        to={to}
        end={end}
        onClick={onNavigate}
        className={({ isActive }) =>
          `flex items-center justify-between rounded-xl px-3.5 py-2.5 text-sm font-medium transition-colors ${
            isActive
              ? 'bg-indigo-50 text-indigo-700'
              : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'
          }`
        }
      >
        <span className="flex items-center gap-3">
          <Icon className="h-4 w-4" />
          {label}
        </span>
        {to === '/modules' && selectedModules.length > 0 && (
          <span className="rounded-full bg-indigo-600 px-2 py-0.5 text-[11px] font-semibold text-white">
            {selectedModules.length}
          </span>
        )}
      </NavLink>
    ));

  return (
    <div className="min-h-screen bg-slate-50 lg:flex">
      {/* Desktop Sidebar */}
      <aside className="hidden lg:flex lg:w-64 lg:flex-col lg:border-r lg:border-slate-200 lg:bg-white">
        <div className="flex h-16 items-center gap-3 border-b border-slate-100 px-6">
          <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-gradient-to-br from-indigo-600 to-violet-600 text-white shadow-xs">
            <Boxes className="h-5 w-5" />
          </div>
          <div>
            <span className="block text-base font-bold tracking-tight text-slate-900">
              StoreForge
            </span>
            <span className="block text-[11px] font-medium text-slate-500">
              Storefront Generator
            </span>
          </div>
        </div>

        <nav className="flex-1 space-y-1 p-4" aria-label="Main navigation">
          {renderNavLinks()}
        </nav>

        <div className="border-t border-slate-100 p-4">
          <div className="rounded-xl border border-slate-200 bg-slate-50 p-3">
            <div className="flex items-center justify-between">
              <span className="text-xs font-semibold text-slate-700">API Status</span>
              <span
                className={`inline-flex items-center gap-1.5 text-[11px] font-semibold ${
                  modulesLoading
                    ? 'text-slate-500'
                    : isUsingFallbackCatalog
                      ? 'text-amber-600'
                      : 'text-emerald-600'
                }`}
              >
                <span
                  className={`h-2 w-2 rounded-full ${
                    modulesLoading
                      ? 'bg-slate-400'
                      : isUsingFallbackCatalog
                        ? 'bg-amber-500'
                        : 'bg-emerald-500'
                  }`}
                />
                {modulesLoading
                  ? 'Checking'
                  : isUsingFallbackCatalog
                    ? 'Offline'
                    : 'Connected'}
              </span>
            </div>
            <p className="mt-1 truncate font-mono text-[11px] text-slate-500" title={API_BASE_URL}>
              {API_BASE_URL}
            </p>
          </div>
        </div>
      </aside>

      {/* Mobile Topbar */}
      <div className="sticky top-0 z-30 border-b border-slate-200 bg-white lg:hidden">
        <div className="flex h-16 items-center justify-between px-4 sm:px-6">
          <div className="flex items-center gap-2.5">
            <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-gradient-to-br from-indigo-600 to-violet-600 text-white">
              <Boxes className="h-4 w-4" />
            </div>
            <span className="text-base font-bold tracking-tight text-slate-900">
              StoreForge
            </span>
          </div>

          <button
            type="button"
            onClick={() => setMobileMenuOpen((open) => !open)}
            aria-label="Toggle navigation menu"
            className="rounded-lg border border-slate-200 p-2 text-slate-600 hover:bg-slate-100"
          >
            {mobileMenuOpen ? <X className="h-5 w-5" /> : <Menu className="h-5 w-5" />}
          </button>
        </div>

        {mobileMenuOpen && (
          <nav className="space-y-1 border-t border-slate-100 bg-white px-4 py-3">
            {renderNavLinks(() => setMobileMenuOpen(false))}
          </nav>
        )}
      </div>

      {/* Main Content */}
      <div className="flex-1">
        <main className="mx-auto max-w-6xl px-4 py-6 sm:px-6 lg:px-8 lg:py-8">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
