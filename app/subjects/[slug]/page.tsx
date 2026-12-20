import { notFound } from 'next/navigation';
import type { Metadata } from 'next';
import SubjectView from '@/components/SubjectView';
import { getSubject, subjects } from '@/data';

export function generateStaticParams() {
  return subjects.map((s) => ({ slug: s.slug }));
}

export async function generateMetadata({ params }: { params: Promise<{ slug: string }> }): Promise<Metadata> {
  const { slug } = await params;
  const subject = getSubject(slug);
  return { title: subject ? `${subject.name} — ابن EST` : 'ابن EST' };
}

export default async function SubjectPage({ params }: { params: Promise<{ slug: string }> }) {
  const { slug } = await params;
  const subject = getSubject(slug);
  if (!subject) notFound();

  return (
    <main className="wrap">
      <SubjectView subject={subject} />
    </main>
  );
}
