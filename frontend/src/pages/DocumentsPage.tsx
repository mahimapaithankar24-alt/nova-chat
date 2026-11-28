import { useCallback, useEffect, useRef, useState, type DragEvent } from 'react';
import { CheckCircle2, FileText, Loader2, Trash2, Upload, XCircle } from 'lucide-react';
import { documentApi } from '../api';
import { errorMessage } from '../api/client';
import type { DocumentItem } from '../types';
import Sidebar from '../components/Sidebar';

const ACCEPT = '.pdf,.docx,.txt,.md,.csv,.html';

function size(bytes: number | null) {
  if (!bytes) return '';
  return bytes > 1024 * 1024 ? `${(bytes / 1024 / 1024).toFixed(1)} MB` : `${Math.ceil(bytes / 1024)} KB`;
}

export default function DocumentsPage() {
  const [docs, setDocs] = useState<DocumentItem[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [uploading, setUploading] = useState(false);
  const [dragging, setDragging] = useState(false);
  const fileInput = useRef<HTMLInputElement>(null);

  const load = useCallback(() => documentApi.list().then(setDocs).catch((e) => setError(errorMessage(e))), []);

  useEffect(() => { load(); }, [load]);

  // Poll while anything is still being indexed.
  useEffect(() => {
    if (!docs.some((d) => d.status === 'PROCESSING')) return;
    const t = setInterval(load, 2000);
    return () => clearInterval(t);
  }, [docs, load]);

  const upload = async (files: FileList | null) => {
    if (!files?.length) return;
    setError(null);
    setUploading(true);
    try {
      for (const f of Array.from(files)) await documentApi.upload(f);
      await load();
    } catch (e) {
      setError(errorMessage(e, 'Upload failed'));
    } finally {
      setUploading(false);
    }
  };

  const onDrop = (e: DragEvent) => {
    e.preventDefault();
    setDragging(false);
    upload(e.dataTransfer.files);
  };

  const remove = async (id: number) => {
    await documentApi.remove(id);
    setDocs((d) => d.filter((x) => x.id !== id));
  };

  return (
    <div className="flex h-full">
      <Sidebar />
      <main className="flex-1 overflow-y-auto">
        <div className="mx-auto max-w-3xl px-6 py-8">
          <h1 className="text-2xl font-semibold">My documents</h1>
          <p className="mt-1 text-sm text-slate-500">
            Upload files, then switch <b>Docs on</b> in a chat to get answers based on them. Only you can search your documents.
          </p>

          <div
            onDragOver={(e) => { e.preventDefault(); setDragging(true); }}
            onDragLeave={() => setDragging(false)}
            onDrop={onDrop}
            onClick={() => fileInput.current?.click()}
            className={`mt-6 flex cursor-pointer flex-col items-center gap-2 rounded-2xl border-2 border-dashed p-8 text-center transition ${dragging
              ? 'border-nova-500 bg-nova-50 dark:bg-slate-800'
              : 'border-slate-300 hover:border-nova-400 dark:border-slate-700'}`}
          >
            {uploading ? <Loader2 className="h-8 w-8 animate-spin text-nova-600" /> : <Upload className="h-8 w-8 text-nova-600" />}
            <p className="font-medium">{uploading ? 'Uploading…' : 'Drop files here or click to choose'}</p>
            <p className="text-xs text-slate-500">PDF, DOCX, TXT, MD, CSV or HTML, up to 20 MB</p>
            <input ref={fileInput} type="file" accept={ACCEPT} multiple hidden onChange={(e) => { upload(e.target.files); e.target.value = ''; }} />
          </div>

          {error && <p className="mt-4 rounded-lg bg-red-50 px-3 py-2 text-sm text-red-700 dark:bg-red-950 dark:text-red-300">{error}</p>}

          <ul className="mt-6 divide-y divide-slate-200 rounded-xl border border-slate-200 bg-white dark:divide-slate-800 dark:border-slate-800 dark:bg-slate-900">
            {docs.length === 0 && <li className="p-4 text-sm text-slate-500">No documents yet.</li>}
            {docs.map((d) => (
              <li key={d.id} className="flex items-center gap-3 p-4">
                <FileText className="h-5 w-5 shrink-0 text-slate-400" />
                <div className="min-w-0 flex-1">
                  <div className="truncate font-medium">{d.fileName}</div>
                  <div className="text-xs text-slate-500">
                    {size(d.fileSize)}
                    {d.status === 'READY' && ` · ${d.chunkCount} chunks`}
                    {d.status === 'FAILED' && d.errorMessage && ` · ${d.errorMessage}`}
                  </div>
                </div>
                {d.status === 'PROCESSING' && <span className="flex items-center gap-1 text-xs text-amber-600"><Loader2 className="h-3 w-3 animate-spin" /> Indexing</span>}
                {d.status === 'READY' && <span className="flex items-center gap-1 text-xs text-nova-600"><CheckCircle2 className="h-3 w-3" /> Ready</span>}
                {d.status === 'FAILED' && <span className="flex items-center gap-1 text-xs text-red-600"><XCircle className="h-3 w-3" /> Failed</span>}
                <button onClick={() => remove(d.id)} title="Delete" className="rounded p-1 text-slate-400 hover:text-red-600">
                  <Trash2 className="h-4 w-4" />
                </button>
              </li>
            ))}
          </ul>
        </div>
      </main>
    </div>
  );
}
