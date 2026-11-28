import { useState, type FormEvent } from 'react';
import { Link } from 'react-router-dom';
import { Sparkles } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { errorMessage } from '../api/client';

export default function AuthPage({ mode }: { mode: 'login' | 'register' }) {
  const { login, register } = useAuth();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [displayName, setDisplayName] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);
  const isLogin = mode === 'login';

  const submit = async (e: FormEvent) => {
    e.preventDefault();
    setError(null);
    setBusy(true);
    try {
      if (isLogin) await login(email, password);
      else await register(email, password, displayName);
    } catch (err) {
      setError(errorMessage(err, isLogin ? 'Could not sign in' : 'Could not create account'));
    } finally {
      setBusy(false);
    }
  };

  const input =
    'w-full rounded-lg border border-slate-300 bg-white px-3 py-2 outline-none focus:border-nova-500 focus:ring-2 focus:ring-nova-500/20 dark:border-slate-700 dark:bg-slate-900';

  return (
    <div className="grid min-h-full place-items-center px-4">
      <form onSubmit={submit} className="w-full max-w-sm space-y-4 rounded-2xl border border-slate-200 bg-white p-8 shadow-sm dark:border-slate-800 dark:bg-slate-900">
        <div className="flex items-center gap-2 text-nova-600">
          <Sparkles className="h-6 w-6" />
          <span className="text-xl font-semibold text-slate-900 dark:text-white">Nova Chat</span>
        </div>
        <p className="text-sm text-slate-500">{isLogin ? 'Welcome back. Sign in to continue.' : 'Create an account to start chatting.'}</p>

        {!isLogin && (
          <input className={input} placeholder="Your name" value={displayName} onChange={(e) => setDisplayName(e.target.value)} required />
        )}
        <input className={input} type="email" placeholder="Email" value={email} onChange={(e) => setEmail(e.target.value)} required />
        <input className={input} type="password" placeholder={isLogin ? 'Password' : 'Password (8+ characters)'} minLength={isLogin ? undefined : 8}
          value={password} onChange={(e) => setPassword(e.target.value)} required />

        {error && <p className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-700 dark:bg-red-950 dark:text-red-300">{error}</p>}

        <button disabled={busy} className="w-full rounded-lg bg-nova-600 py-2 font-medium text-white hover:bg-nova-700 disabled:opacity-60">
          {busy ? 'Please wait…' : isLogin ? 'Sign in' : 'Create account'}
        </button>
        <p className="text-center text-sm text-slate-500">
          {isLogin ? 'New here? ' : 'Already have an account? '}
          <Link className="font-medium text-nova-600 hover:underline" to={isLogin ? '/register' : '/login'}>
            {isLogin ? 'Create an account' : 'Sign in'}
          </Link>
        </p>
      </form>
    </div>
  );
}
