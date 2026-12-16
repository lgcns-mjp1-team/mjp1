export async function api(path: string, options?: RequestInit): Promise<any> {
  const accessToken = localStorage.getItem('accessToken');
  const res = await fetch(`${process.env.NEXT_PUBLIC_API_URL}${path}`, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...(accessToken ? { Authorization: `Bearer ${accessToken}` } : {}),
      ...options?.headers
    }
  });
  const json = await res.json();
  if (!json.success) throw new Error(json.error?.message ?? '요청에 실패했어요');
  return json.data;
}
