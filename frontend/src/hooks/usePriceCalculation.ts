import { useState, useCallback, useEffect, useRef } from 'react';
import type {
  ProductOfferingPrice,
  ProductOfferingPriceAlteration,
  Money,
  SimulationLineItem,
  SimulationResult,
} from '../types/tmf620';

interface PriceLineInput {
  offeringId: string;
  offeringName: string;
  quantity: number;
  price: ProductOfferingPrice;
}

function applyAlteration(baseAmount: number, alteration: ProductOfferingPriceAlteration): number {
  if (alteration.percentage) {
    return baseAmount * (alteration.percentage / 100);
  }
  if (alteration.price) {
    return alteration.price.value;
  }
  return 0;
}

function calculateLineItem(input: PriceLineInput): SimulationLineItem {
  const baseValue = (input.price.price?.value || 0) * input.quantity;
  const baseCurrency = input.price.price?.unit || 'USD';

  const alterations: SimulationLineItem['alterations'] = [];
  let discountTotal = 0;
  let surchargeTotal = 0;
  let taxTotal = 0;

  // Apply price alterations
  if (input.price.productOfferingPriceAlteration) {
    for (const alt of input.price.productOfferingPriceAlteration) {
      const amount = applyAlteration(baseValue, alt);
      const isDiscount = amount < 0 || alt.name.toLowerCase().includes('discount');
      const type = isDiscount ? 'discount' : 'surcharge';
      alterations.push({
        name: alt.name,
        amount: { value: isDiscount ? -Math.abs(amount) : amount, unit: baseCurrency },
        type,
      });
      if (isDiscount) discountTotal += Math.abs(amount);
      else surchargeTotal += amount;
    }
  }

  // Apply taxes
  if (input.price.tax) {
    for (const tax of input.price.tax) {
      const taxAmount = (baseValue - discountTotal + surchargeTotal) * ((tax.taxRate || 0) / 100);
      alterations.push({
        name: tax.taxCategory || 'Tax',
        amount: { value: taxAmount, unit: baseCurrency },
        type: 'tax',
      });
      taxTotal += taxAmount;
    }
  }

  const effectiveValue = baseValue - discountTotal + surchargeTotal + taxTotal;

  return {
    offeringId: input.offeringId,
    offeringName: input.offeringName,
    quantity: input.quantity,
    basePrice: { value: baseValue, unit: baseCurrency },
    alterations,
    effectivePrice: { value: Math.max(0, effectiveValue), unit: baseCurrency },
  };
}

export function usePriceCalculation() {
  const [lines, setLines] = useState<PriceLineInput[]>([]);
  const [result, setResult] = useState<SimulationResult | null>(null);
  const debounceRef = useRef<ReturnType<typeof setTimeout>>();

  const calculate = useCallback((inputs: PriceLineInput[]): SimulationResult => {
    const lineItems = inputs.map(calculateLineItem);
    const currency = lineItems[0]?.basePrice.unit || 'USD';

    const subtotal: Money = {
      value: lineItems.reduce((sum, li) => sum + li.basePrice.value, 0),
      unit: currency,
    };
    const totalDiscount: Money = {
      value: lineItems.reduce(
        (sum, li) => sum + li.alterations.filter((a) => a.type === 'discount').reduce((s, a) => s + Math.abs(a.amount.value), 0),
        0
      ),
      unit: currency,
    };
    const totalTax: Money = {
      value: lineItems.reduce(
        (sum, li) => sum + li.alterations.filter((a) => a.type === 'tax').reduce((s, a) => s + a.amount.value, 0),
        0
      ),
      unit: currency,
    };
    const grandTotal: Money = {
      value: lineItems.reduce((sum, li) => sum + li.effectivePrice.value, 0),
      unit: currency,
    };

    return {
      lineItems,
      subtotal,
      totalDiscount,
      totalTax,
      grandTotal,
      warnings: [],
      appliedRules: [],
    };
  }, []);

  // Auto-recalculate with debounce
  useEffect(() => {
    if (debounceRef.current) clearTimeout(debounceRef.current);
    debounceRef.current = setTimeout(() => {
      if (lines.length > 0) {
        setResult(calculate(lines));
      } else {
        setResult(null);
      }
    }, 200);
    return () => {
      if (debounceRef.current) clearTimeout(debounceRef.current);
    };
  }, [lines, calculate]);

  const addLine = useCallback((line: PriceLineInput) => {
    setLines((prev) => [...prev, line]);
  }, []);

  const removeLine = useCallback((index: number) => {
    setLines((prev) => prev.filter((_, i) => i !== index));
  }, []);

  const updateLine = useCallback((index: number, updates: Partial<PriceLineInput>) => {
    setLines((prev) => prev.map((l, i) => (i === index ? { ...l, ...updates } : l)));
  }, []);

  const clearLines = useCallback(() => {
    setLines([]);
    setResult(null);
  }, []);

  return {
    lines,
    result,
    addLine,
    removeLine,
    updateLine,
    clearLines,
    recalculate: () => {
      if (lines.length > 0) setResult(calculate(lines));
    },
  };
}
