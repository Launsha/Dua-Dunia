import { Backpack, Briefcase, ScrollText, Swords } from 'lucide-react';
import type { GameTab } from '../game/types';

interface BottomNavProps {
  activeTab: GameTab;
  onSelectTab: (tab: GameTab) => void;
  inventoryCount: number;
}

const TABS: Array<{
  id: GameTab;
  label: string;
  accent: string;
  icon: typeof Briefcase;
}> = [
  { id: 'REAL', label: 'Dunia Nyata', accent: '#f59e0b', icon: Briefcase },
  { id: 'FANTASY', label: 'Fantasi', accent: '#8b5cf6', icon: Swords },
  { id: 'INVENTORY', label: 'Inventori', accent: '#f59e0b', icon: Backpack },
  { id: 'LOG', label: 'Catatan', accent: '#8b5cf6', icon: ScrollText },
];

export function BottomNav({ activeTab, onSelectTab, inventoryCount }: BottomNavProps) {
  return (
    <nav
      aria-label="Navigasi utama"
      className="fixed bottom-0 left-0 right-0 z-30 bg-[#0f0f14] border-t border-white/[0.08]"
    >
      <div className="max-w-3xl mx-auto grid grid-cols-4 h-16">
        {TABS.map((tab) => {
          const isActive = activeTab === tab.id;
          const Icon = tab.icon;
          const activeColor =
            activeTab === 'FANTASY' && tab.id !== 'REAL'
              ? '#8b5cf6'
              : tab.id === 'FANTASY'
                ? '#8b5cf6'
                : '#f59e0b';

          const labelText =
            tab.id === 'INVENTORY' && inventoryCount > 0 ? `${tab.label} (${inventoryCount})` : tab.label;

          return (
            <button
              key={tab.id}
              type="button"
              onClick={() => onSelectTab(tab.id)}
              aria-current={isActive ? 'page' : undefined}
              className="press-scale min-h-[48px] flex flex-col items-center justify-center gap-1 px-1 transition-colors focus-visible:outline-2 focus-visible:outline-inset focus-visible:outline-[#f59e0b]"
              style={{
                color: isActive ? activeColor : '#8e8a82',
              }}
            >
              <Icon className="w-5 h-5" strokeWidth={isActive ? 2.3 : 1.8} aria-hidden="true" />
              <span className="text-[11px] font-medium leading-none whitespace-nowrap tabular-nums">
                {labelText}
              </span>
            </button>
          );
        })}
      </div>
    </nav>
  );
}
