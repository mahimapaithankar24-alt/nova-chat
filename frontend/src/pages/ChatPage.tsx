import { useCallback, useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { conversationApi, type ConversationInput } from '../api';
import type { Conversation, Persona } from '../types';
import Sidebar from '../components/Sidebar';
import ChatWindow from '../components/ChatWindow';
import NewChatPanel from '../components/NewChatPanel';

export default function ChatPage() {
  const { conversationId } = useParams();
  const activeId = conversationId ? Number(conversationId) : undefined;
  const navigate = useNavigate();
  const [conversations, setConversations] = useState<Conversation[]>();
  const [personas, setPersonas] = useState<Persona[]>([]);

  const reload = useCallback(() => {
    conversationApi.list().then(setConversations).catch(() => setConversations([]));
  }, []);

  useEffect(() => {
    reload();
    conversationApi.personas().then(setPersonas).catch(() => setPersonas([]));
  }, [reload]);

  const active = conversations?.find((c) => c.id === activeId);

  useEffect(() => {
    if (conversations && activeId && !active) navigate('/', { replace: true });
  }, [conversations, activeId, active, navigate]);

  const start = async (input: ConversationInput) => {
    const created = await conversationApi.create(input);
    setConversations((list) => [created, ...(list ?? [])]);
    navigate(`/c/${created.id}`);
  };

  const remove = async (id: number) => {
    if (!window.confirm('Delete this chat? This cannot be undone.')) return;
    await conversationApi.remove(id);
    setConversations((list) => list?.filter((c) => c.id !== id));
    if (id === activeId) navigate('/');
  };

  const changed = (c: Conversation) => setConversations((list) => list?.map((x) => (x.id === c.id ? c : x)));

  return (
    <div className="flex h-full">
      <Sidebar conversations={conversations} activeId={activeId} onNewChat={() => navigate('/')} onDelete={remove} />
      {active ? (
        <ChatWindow
          key={active.id}
          conversation={active}
          personas={personas}
          onChanged={changed}
          onActivity={reload}
        />
      ) : (
        <NewChatPanel onStart={start} />
      )}
    </div>
  );
}
