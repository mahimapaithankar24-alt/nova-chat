import { useState } from 'react';
import ReactMarkdown from 'react-markdown';
import remarkGfm from 'remark-gfm';
import { Check, Copy, Sparkles } from 'lucide-react';

interface Props {
  role: 'USER' | 'ASSISTANT';
  content: string;
  streaming?: boolean;
}

export default function MessageBubble({ role, content, streaming }: Props) {
  const [copied, setCopied] = useState(false);
  const isUser = role === 'USER';

  const copy = async () => {
    await navigator.clipboard.writeText(content);
    setCopied(true);
    setTimeout(() => setCopied(false), 1500);
  };

  if (isUser) {
    return (
      <div className="flex justify-end">
        <div className="max-w-[80%] whitespace-pre-wrap rounded-2xl rounded-br-sm bg-nova-600 px-4 py-2 text-white">{content}</div>
      </div>
    );
  }

  return (
    <div className="group flex gap-3">
      <div className="mt-1 grid h-7 w-7 shrink-0 place-items-center rounded-full bg-nova-100 text-nova-700 dark:bg-slate-800 dark:text-nova-400">
        <Sparkles className="h-4 w-4" />
      </div>
      <div className="min-w-0 flex-1">
        <div className="prose-nova leading-relaxed">
          {content ? <ReactMarkdown remarkPlugins={[remarkGfm]}>{content}</ReactMarkdown> : null}
          {streaming && <span className="ml-0.5 inline-block h-4 w-2 animate-pulse bg-nova-500 align-middle" />}
        </div>
        {!streaming && content && (
          <button onClick={copy} className="mt-1 flex items-center gap-1 text-xs text-slate-400 opacity-0 transition group-hover:opacity-100 hover:text-slate-600">
            {copied ? <Check className="h-3 w-3" /> : <Copy className="h-3 w-3" />} {copied ? 'Copied' : 'Copy'}
          </button>
        )}
      </div>
    </div>
  );
}
