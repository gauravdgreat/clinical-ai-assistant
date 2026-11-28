import { useState, useEffect, useRef } from 'react';
import { fetchChatHistoryRest, sendMessageRest, clearChatHistoryRest, } from '../services/chatApi';

export default function ChatPage() {
    const [messages, setMessages] = useState([]);
    const [input, setInput] = useState('');
    const [isLoading, setIsLoading] = useState(false);
    const [error, setError] = useState(null);
    const messagesEndRef = useRef(null);

    useEffect(() => {
        const loadHistory = async () => {
            try {
                const history = await fetchChatHistoryRest();
                setMessages(history);
            } catch (err) {
                setError('Could not connect to backend. Make sure Spring Boot is running on port 8080.');
            }
        };
        loadHistory();
    }, []);

    useEffect(() => {
        messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
    }, [messages, isLoading]);

    const handleSend = async (e) => {
        e.preventDefault();
        const trimmed = input.trim();
        if (!trimmed || isLoading) return;

        setInput('');
        setError(null);
        setIsLoading(true);

        try {
            const response = await sendMessageRest(trimmed);
            setMessages((prev) => [...prev, response.userMessage, response.assistantMessage]);
        } catch (err) {
            setError('Failed to send message. Please try again.');
            setInput(trimmed);
        } finally {
            setIsLoading(false);
        }
    };

    const handleClear = async () => {
        if (isLoading) return;
        setError(null);
        try {
            await clearChatHistoryRest();
            setMessages([]);
        } catch (err) {
            setError('Failed to clear chat history.');
        }
    };

    return (
        <div className="flex flex-col h-screen bg-slate-50 text-slate-900 antialiased">
            <header className="sticky top-0 z-10 bg-white/80 backdrop-blur-md border-b border-slate-200/80">
                <div className="max-w-3xl mx-auto px-4 sm:px-6 h-16 flex items-center justify-between">
                    <div className="flex items-center gap-3">
                        <div className="h-9 w-9 rounded-xl bg-teal-600 text-white flex items-center justify-center shadow-sm">
                            <svg
                                className="h-5 w-5"
                                fill="none"
                                viewBox="0 0 24 24"
                                stroke="currentColor"
                                strokeWidth={2}
                            >
                                <path
                                    strokeLinecap="round"
                                    strokeLinejoin="round"
                                    d="M12 4.5v15m7.5-7.5h-15"
                                />
                            </svg>
                        </div>
                        <div>
                            <h1 className="text-sm font-semibold text-slate-900 tracking-tight">
                                Clinical AI Assistant
                            </h1>
                            <div className="flex items-center gap-1.5">
                                <span className="h-2 w-2 rounded-full bg-emerald-500"></span>
                                <span className="text-xs text-slate-500">
                                    {isLoading ? 'Thinking...' : 'Ready to assist'}
                                </span>
                            </div>
                        </div>
                    </div>

                    <button
                        type="button"
                        onClick={handleClear}
                        disabled={isLoading || messages.length === 0}
                        className="text-xs font-medium text-slate-500 hover:text-red-600 px-3 py-1.5 rounded-lg hover:bg-red-50 disabled:opacity-40 disabled:cursor-not-allowed transition-colors cursor-pointer"
                    >
                        Clear Chat
                    </button>
                </div>
            </header>

            <main className="flex-1 overflow-y-auto">
                <div className="max-w-3xl mx-auto px-4 sm:px-6 py-8 space-y-6">
                    {error && (
                        <div className="bg-red-50 border border-red-200 text-red-700 text-xs rounded-xl px-4 py-3 flex items-center justify-between">
                            <span>{error}</span>
                            <button
                                type="button"
                                onClick={() => setError(null)}
                                className="font-semibold hover:underline cursor-pointer"
                            >
                                Dismiss
                            </button>
                        </div>
                    )}

                    {messages.length === 0 && !isLoading && !error && (
                        <div className="text-center text-sm text-slate-400 py-12">
                            No messages yet. Ask a clinical question to start.
                        </div>
                    )}

                    {messages.map((msg) => (
                        <div
                            key={msg.id}
                            className={`flex items-start gap-3 ${msg.role === 'user' ? 'justify-end' : 'justify-start'
                                }`}
                        >
                            {msg.role === 'assistant' && (
                                <div className="h-8 w-8 rounded-lg bg-teal-50 border border-teal-200/70 text-teal-700 flex items-center justify-center shrink-0 text-xs font-bold">
                                    AI
                                </div>
                            )}

                            <div
                                className={`max-w-[80%] rounded-2xl px-4 py-3 text-sm leading-relaxed ${msg.role === 'user'
                                        ? 'bg-teal-600 text-white rounded-br-sm shadow-sm'
                                        : 'bg-white text-slate-800 rounded-bl-sm shadow-xs ring-1 ring-slate-200/80'
                                    }`}
                            >
                                {msg.content}
                            </div>
                        </div>
                    ))}

                    {isLoading && (
                        <div className="flex items-start gap-3 justify-start">
                            <div className="h-8 w-8 rounded-lg bg-teal-50 border border-teal-200/70 text-teal-700 flex items-center justify-center shrink-0 text-xs font-bold">
                                AI
                            </div>
                            <div className="bg-white text-slate-500 rounded-2xl rounded-bl-sm px-4 py-3 text-sm shadow-xs ring-1 ring-slate-200/80">
                                Analyzing...
                            </div>
                        </div>
                    )}

                    <div ref={messagesEndRef} />
                </div>
            </main>

            <footer className="bg-linear-to-t from-slate-50 via-slate-50 to-transparent pt-2 pb-6 px-4 sm:px-6">
                <form
                    onSubmit={handleSend}
                    className="max-w-3xl mx-auto bg-white rounded-2xl shadow-md shadow-slate-200/60 ring-1 ring-slate-200 p-2 flex items-center gap-2 focus-within:ring-2 focus-within:ring-teal-500/40 transition-shadow"
                >
                    <input
                        type="text"
                        value={input}
                        onChange={(e) => setInput(e.target.value)}
                        disabled={isLoading}
                        placeholder="Ask a clinical question..."
                        className="flex-1 bg-transparent px-3 py-2 text-sm text-slate-800 placeholder:text-slate-400 focus:outline-none disabled:opacity-50"
                    />
                    <button
                        type="submit"
                        disabled={!input.trim() || isLoading}
                        className="bg-teal-600 text-white px-4 py-2 rounded-xl text-sm font-medium hover:bg-teal-700 disabled:opacity-40 disabled:cursor-not-allowed transition-colors cursor-pointer"
                    >
                        {isLoading ? 'Sending...' : 'Send'}
                    </button>
                </form>
                <p className="max-w-3xl mx-auto text-center text-[11px] text-slate-400 mt-2.5">
                    AI-generated responses are for clinical support only and should be verified.
                </p>
            </footer>
        </div>
    );
}