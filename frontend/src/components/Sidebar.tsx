import { Link, NavLink, useNavigate } from 'react-router-dom';
import { FileText, LogOut, MessageSquarePlus, Moon, Sparkles, Sun, Trash2 } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useTheme } from '../context/ThemeContext';
import type { Conversation } from '../types';

interface Props {
  conversations?: Conversation[];
  activeId?: number;
  onNewChat?: () => void;
  onDelete?: (id: number) => void;
}

export default function Sidebar({ conversations, activeId, onNewChat, onDelete }: Props) {
  const { user, logout } = useAuth();
  const { theme, toggle } = useTheme();
  const navigate = useNavigate();

  return (
    <aside className="flex w-72 shrink-0 flex-col border-r border-slate-200 bg-white dark:border-slate-800 dark:bg-slate-900">
      <Link to="/" className="flex items-center gap-2 px-4 py-4 text-nova-600">
        <Sparkles className="h-5 w-5" />
        <span className="font-semibold text-slate-900 dark:text-white">Nova Chat</span>
      </Link>

      <div className="px-3">
        <button
          onClick={onNewChat ?? (() => navigate('/'))}
          className="flex w-full items-center justify-center gap-2 rounded-lg bg-nova-600 py-2 text-sm font-medium text-white hover:bg-nova-700"
        >
          <MessageSquarePlus className="h-4 w-4" /> New chat
        </button>
      </div>

      <nav className="mt-4 flex-1 space-y-0.5 overflow-y-auto px-2">
        {conversations?.length === 0 && <p className="px-3 py-2 text-sm text-slate-500">No chats yet.</p>}
        {conversations?.map((c) => (
          <div key={c.id} className={`group flex items-center rounded-lg ${c.id === activeId ? 'bg-nova-50 dark:bg-slate-800' : 'hover:bg-slate-100 dark:hover:bg-slate-800/60'}`}>
            <Link to={`/c/${c.id}`} className="min-w-0 flex-1 truncate px-3 py-2 text-sm">{c.title}</Link>
            {onDelete && (
              <button
                title="Delete chat"
                onClick={() => onDelete(c.id)}
                className="mr-1 hidden rounded p-1 text-slate-400 hover:text-red-600 group-hover:block"
              >
                <Trash2 className="h-4 w-4" />
              </button>
            )}
          </div>
        ))}
      </nav>

      <div className="space-y-1 border-t border-slate-200 p-2 text-sm dark:border-slate-800">
        <NavLink to="/documents" className={({ isActive }) => `flex items-center gap-2 rounded-lg px-3 py-2 ${isActive ? 'bg-nova-50 dark:bg-slate-800' : 'hover:bg-slate-100 dark:hover:bg-slate-800/60'}`}>
          <FileText className="h-4 w-4" /> My documents
        </NavLink>
        <button onClick={toggle} className="flex w-full items-center gap-2 rounded-lg px-3 py-2 hover:bg-slate-100 dark:hover:bg-slate-800/60">
          {theme === 'dark' ? <Sun className="h-4 w-4" /> : <Moon className="h-4 w-4" />} {theme === 'dark' ? 'Light mode' : 'Dark mode'}
        </button>
        <button onClick={logout} className="flex w-full items-center gap-2 rounded-lg px-3 py-2 hover:bg-slate-100 dark:hover:bg-slate-800/60">
          <LogOut className="h-4 w-4" /> Sign out <span className="ml-auto truncate text-xs text-slate-400">{user?.displayName}</span>
        </button>
      </div>
    </aside>
  );
}
