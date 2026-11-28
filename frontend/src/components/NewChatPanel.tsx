import { useEffect, useState } from 'react';
import { BookOpen, Sparkles } from 'lucide-react';
import { conversationApi, type ConversationInput } from '../api';
import type { Persona, PersonaId } from '../types';

/** Shown when no chat is open: pick a persona, optional instructions, and whether to use documents. */
export default function NewChatPanel({ onStart }: { onStart: (input: ConversationInput) => void }) {
  const [personas, setPersonas] = useState<Persona[]>([]);
  const [persona, setPersona] = useState<PersonaId>('ASSISTANT');
  const [instructions, setInstructions] = useState('');
  const [useDocuments, setUseDocuments] = useState(false);

  useEffect(() => { conversationApi.personas().then(setPersonas).catch(() => setPersonas([])); }, []);

  return (
    <div className="mx-auto flex w-full max-w-2xl flex-1 flex-col justify-center px-6 py-10">
      <div className="mb-6 flex items-center gap-2 text-nova-600">
        <Sparkles className="h-6 w-6" />
        <h1 className="text-2xl font-semibold text-slate-900 dark:text-white">Start a new chat</h1>
      </div>

      <p className="mb-2 text-sm font-medium text-slate-600 dark:text-slate-300">Choose a persona</p>
      <div className="grid gap-2 sm:grid-cols-2">
        {personas.map((p) => (
          <button
            key={p.id}
            onClick={() => setPersona(p.id)}
            className={`rounded-xl border p-3 text-left transition ${persona === p.id
              ? 'border-nova-500 bg-nova-50 ring-2 ring-nova-500/20 dark:bg-slate-800'
              : 'border-slate-200 bg-white hover:border-slate-300 dark:border-slate-800 dark:bg-slate-900'}`}
          >
            <div className="font-medium">{p.label}</div>
            <div className="text-sm text-slate-500">{p.description}</div>
          </button>
        ))}
      </div>

      <label className="mt-5 mb-2 block text-sm font-medium text-slate-600 dark:text-slate-300">
        Extra instructions <span className="font-normal text-slate-400">(optional)</span>
      </label>
      <textarea
        value={instructions}
        onChange={(e) => setInstructions(e.target.value)}
        rows={3}
        placeholder="e.g. Answer in Hindi. I'm a beginner in Java."
        className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm outline-none focus:border-nova-500 dark:border-slate-700 dark:bg-slate-900"
      />

      <label className="mt-4 flex cursor-pointer items-center gap-2 text-sm">
        <input type="checkbox" checked={useDocuments} onChange={(e) => setUseDocuments(e.target.checked)} className="accent-nova-600" />
        <BookOpen className="h-4 w-4 text-nova-600" /> Answer using my uploaded documents
      </label>

      <button
        onClick={() => onStart({ persona, customInstructions: instructions || undefined, useDocuments })}
        className="mt-6 self-start rounded-lg bg-nova-600 px-5 py-2 font-medium text-white hover:bg-nova-700"
      >
        Start chatting
      </button>
    </div>
  );
}
