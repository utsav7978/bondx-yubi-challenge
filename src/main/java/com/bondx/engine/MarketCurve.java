package com.bondx.engine;
import java.math.*; import java.time.LocalDate; import java.util.*;
public record MarketCurve(LocalDate valuationDate, List<Node> nodes) {
 public record Node(BigDecimal year, BigDecimal zeroRate) { public Node { if(year==null||year.signum()<0||zeroRate==null||zeroRate.compareTo(BigDecimal.ONE.negate())<=0) throw new IllegalArgumentException("Invalid curve node"); } }
 public MarketCurve { if(valuationDate==null||nodes==null||nodes.isEmpty()) throw new IllegalArgumentException("Curve requires valuation date and nodes"); nodes=nodes.stream().sorted(Comparator.comparing(Node::year)).toList(); if(nodes.get(0).year().signum()!=0) throw new IllegalArgumentException("Curve must include a year-zero node"); for(int i=1;i<nodes.size();i++) if(nodes.get(i-1).year().compareTo(nodes.get(i).year())==0) throw new IllegalArgumentException("Duplicate curve tenor"); }
 public MarketCurve parallelShift(BigDecimal shift) {
  if (shift == null) throw new IllegalArgumentException("Curve shift is required");
  return new MarketCurve(valuationDate, nodes.stream().map(n -> new Node(n.year(), n.zeroRate().add(shift))).toList());
 }
 public BigDecimal rateAt(BigDecimal t) { if(t.signum()<0) throw new IllegalArgumentException("Negative tenor"); if(t.compareTo(nodes.get(0).year())<=0)return nodes.get(0).zeroRate(); for(int i=1;i<nodes.size();i++){Node a=nodes.get(i-1),b=nodes.get(i);if(t.compareTo(b.year())<=0){BigDecimal w=t.subtract(a.year()).divide(b.year().subtract(a.year()),MathContext.DECIMAL128);return a.zeroRate().add(b.zeroRate().subtract(a.zeroRate()).multiply(w));}} return nodes.get(nodes.size()-1).zeroRate(); }
}
