"use server";

const API_URL = process.env.API_INTERNAL_URL ?? "http://localhost:8080/api/v1";

export type HelloResponse = {
    hello: string;
    personalizedHello: string;
};

async function requestGreeting(
    path: string,
    method = "GET",
    body?: { name: string },
): Promise<string> {
    const response = await fetch(`${API_URL}${path}`, {
        method,
        headers: body ? { "Content-Type": "application/json" } : undefined,
        body: body ? JSON.stringify(body) : undefined,
        cache: "no-store",
    });

    if (!response.ok) {
        throw new Error(`API request failed with status ${response.status}`);
    }

    return response.text();
}

export async function getHelloGreetings(name: string): Promise<HelloResponse> {
    const normalizedName = name.trim() || "World";

    const [hello, personalizedHello] = await Promise.all([
        requestGreeting("/hello"),
        requestGreeting(`/hello/${encodeURIComponent(normalizedName)}`),
    ]);

    return { hello, personalizedHello };
}

export async function postHello(name: string): Promise<string> {
    return requestGreeting("/hello", "POST", { name });
}

export async function putHello(name: string): Promise<string> {
    return requestGreeting(`/hello/${encodeURIComponent(name)}`, "PUT", {
        name: `${name} Replacement`,
    });
}

export async function patchHello(name: string): Promise<string> {
    return requestGreeting(`/hello/${encodeURIComponent(name)}`, "PATCH", {
        name: `${name} Updated`,
    });
}

export async function deleteHello(name: string): Promise<string> {
    return requestGreeting(`/hello/${encodeURIComponent(name)}`, "DELETE");
}
