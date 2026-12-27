"use client";

import { useState, useTransition } from "react";
import {
    deleteHello,
    getHelloGreetings,
    patchHello,
    postHello,
    putHello,
} from "./actions";

const examples = [
    {
        method: "GET",
        action: async (name: string) => {
            const greetings = await getHelloGreetings(name);
            return `${greetings.hello} ${greetings.personalizedHello}`;
        },
    },
    { method: "POST", action: postHello },
    { method: "PUT", action: putHello },
    { method: "PATCH", action: patchHello },
    { method: "DELETE", action: deleteHello },
];

export function HttpMethodExamples() {
    const [result, setResult] = useState("Choose a method to call the API.");
    const [isPending, startTransition] = useTransition();

    function runExample(action: (name: string) => Promise<string>) {
        startTransition(async () => {
            try {
                setResult(await action("Next.js"));
            } catch (error) {
                setResult(
                    error instanceof Error ? error.message : "Request failed",
                );
            }
        });
    }

    return (
        <section className="mt-8">
            <h2 className="mb-3 text-xl font-semibold">HTTP method examples</h2>
            <div className="flex flex-wrap gap-2">
                {examples.map(({ method, action }) => (
                    <button
                        className="rounded bg-foreground px-4 py-2 text-background disabled:opacity-50"
                        disabled={isPending}
                        key={method}
                        onClick={() => runExample(action)}
                        type="button"
                    >
                        {method}
                    </button>
                ))}
            </div>
            <p className="mt-4 font-mono">
                {isPending ? "Loading..." : result}
            </p>
        </section>
    );
}
