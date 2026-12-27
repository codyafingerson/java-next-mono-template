import { HttpMethodExamples } from "./http-method-examples";

export default function Home() {
    return (
        <main className="p-8">
            <h1 className="mb-4 text-2xl font-bold">API Greetings</h1>
            <HttpMethodExamples />
        </main>
    );
}
