import { useEffect, useRef, useState } from 'react';
import { BookOpen, Download } from 'lucide-react';
import { chatApi, conversationApi } from '../api';
import { errorMessage } from '../api/client';
import type { ChatMessage, Conversation, Persona, PersonaId } from '../types';
import MessageBubble from './MessageBubble';
import Composer from './Composer';

interface Props {
  conversation: Conversation;
  personas: Persona[];
  onChanged: (c: Conversation) => void;
  onActivity: () => void;
}

export default function ChatWindow({ conversation, personas, onChanged, onActivity }: Props) {
  const [messages, setMessages] = useState<ChatMessage[]>([]);
  const [streamingText, setStreamingText] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const stopRef = useRef<(() => void) | null>(null);
  const bottomRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    setMessages([]);
    setError(null);
    chatApi.history(conversation.id).then(setMessages).catch((e) => setError(errorMessage(e)));
    return () => stopRef.current?.();
  }, [conversation.id]);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages, streamingText]);

  const send = (text: string) => {
    setError(null);
    const temp: ChatMessage = { id: -Date.now(), role: 'USER', content: text, model: null, createdAt: new Date().toISOString() };
    setMessages((m) => [...m, temp]);
    setStreamingText('');
    let acc = '';

    stopRef.current = chatApi.stream(conversation.id, text, {
      onDelta: (d) => { acc += d; setStreamingText(acc); },
      onDone: ({ messageId, title }) => {
        setMessages((m) => [...m, { id: messageId, role: 'ASSISTANT', content: acc, model: null, createdAt: new Date().toISOString() }]);
        setStreamingText(null);
        stopRef.current = null;
        if (title !== conversation.title) onChanged({ ...conversation, title });
        onActivity();
      },
      onError: (msg) => {
        setStreamingText(null);
        stopRef.current = null;
        setError(msg);
      },
    });
  };

  const stop = () => {
    stopRef.current?.();
    stopRef.current = null;
    if (streamingText) {
      setMessages((m) => [...m, { id: -Date.now(), role: 'ASSISTANT', content: streamingText + '\n\n_(stopped)_', model: null, createdAt: new Date().toISOString() }]);
    }
    setStreamingText(null);
  };

  const update = async (patch: { persona?: PersonaId; useDocuments?: boolean }) => {
    try {
      onChanged(await conversationApi.update(conversation.id, patch));
    } catch (e) {
      setError(errorMessage(e));
    }
  };

  return (
    <section className="flex min-w-0 flex-1 flex-col">
      <header className="flex flex-wrap items-center gap-3 border-b border-slate-200 bg-white px-5 py-3 dark:border-slate-800 dark:bg-slate-900">
        <h2 className="min-w-0 flex-1 truncate font-medium">{conversation.title}</h2>
        <select
          value={conversation.persona}
          onChange={(e) => update({ persona: e.target.value as PersonaId })}
          className="rounded-lg border border-slate-300 bg-white px-2 py-1 text-sm dark:border-slate-700 dark:bg-slate-950"
          title="Persona"
        >
          {personas.map((p) => <option key={p.id} value={p.id}>{p.label}</option>)}
        </select>
        <button
          onClick={() => update({ useDocuments: !conversation.useDocuments })}
          title="Ground answers in your uploaded documents"
          className={`flex items-center gap-1 rounded-lg border px-2 py-1 text-sm ${conversation.useDocuments
            ? 'border-nova-500 bg-nova-50 text-nova-700 dark:bg-slate-800 dark:text-nova-400'
            : 'border-slate-300 text-slate-500 dark:border-slate-700'}`}
        >
          <BookOpen className="h-4 w-4" /> Docs {conversation.useDocuments ? 'on' : 'off'}
        </button>
        <button
          onClick={() => conversationApi.exportMarkdown(conversation.id).catch((e) => setError(errorMessage(e)))}
          title="Download as Markdown"
          className="flex items-center gap-1 rounded-lg border border-slate-300 px-2 py-1 text-sm text-slate-600 hover:bg-slate-100 dark:border-slate-700 dark:text-slate-300 dark:hover:bg-slate-800"
        >
          <Download className="h-4 w-4" /> Export
        </button>
      </header>

      <div className="flex-1 overflow-y-auto">
        <div className="mx-auto max-w-3xl space-y-5 px-5 py-6">
          {messages.length === 0 && streamingText === null && (
            <p className="pt-16 text-center text-slate-500">Ask Nova anything to get started.</p>
          )}
          {messages.map((m) => <MessageBubble key={m.id} role={m.role} content={m.content} />)}
          {streamingText !== null && <MessageBubble role="ASSISTANT" content={streamingText} streaming />}
          {error && <p className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-700 dark:bg-red-950 dark:text-red-300">{error}</p>}
          <div ref={bottomRef} />
        </div>
      </div>

      <Composer busy={streamingText !== null} onSend={send} onStop={stop} />
    </section>
  );
}
