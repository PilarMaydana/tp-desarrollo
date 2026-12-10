'use client';

import React from 'react';
import Link from 'next/link';

export interface BreadcrumbItem {
  label: string;
  href?: string;
  onClick?: () => void;
}

export interface BreadcrumbsProps {
  items: BreadcrumbItem[];
  className?: string;
}

export const Breadcrumbs: React.FC<BreadcrumbsProps> = ({ items, className = '' }) => {
  return (
    <nav
      aria-label="Migas de pan"
      className={`flex flex-wrap items-center gap-2 text-sm text-[#757575] font-medium ${className}`}
    >
      {items.map((item, idx) => {
        const isLast = idx === items.length - 1;

        return (
          <React.Fragment key={`${item.label}-${idx}`}>
            {idx > 0 && (
              <span className="text-[#9E9E9E]" aria-hidden="true">
                &gt;
              </span>
            )}

            {isLast ? (
              <span className="font-semibold text-[#3F2581]">{item.label}</span>
            ) : item.onClick ? (
              <button
                type="button"
                onClick={item.onClick}
                className="hover:text-[#3F2581] transition-colors cursor-pointer"
              >
                {item.label}
              </button>
            ) : item.href ? (
              <Link
                href={item.href}
                className="hover:text-[#3F2581] transition-colors"
              >
                {item.label}
              </Link>
            ) : (
              <span>{item.label}</span>
            )}
          </React.Fragment>
        );
      })}
    </nav>
  );
};

export default Breadcrumbs;
