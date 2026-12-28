package com.bartolito.rrhh.service;

import com.bartolito.rrhh.repository.PrecontaRepository;

import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.*;

@Service
public class PrecontaService {
    private static final BigDecimal Z=BigDecimal.ZERO.setScale(2);
    private final PrecontaRepository repo;
    public PrecontaService(PrecontaRepository repo){this.repo=repo;}
    static String t(Map<String,Object> r,String k){Object v=r.get(k);return v==null?"":v.toString().trim();}
    static BigDecimal n(Map<String,Object> r,String k){Object v=r.get(k);return v==null?Z:new BigDecimal(v.toString());}
    static Map<String,Object> m(Object... a){Map<String,Object> r=new LinkedHashMap<>();for(int i=0;i<a.length;i+=2)r.put((String)a[i],a[i+1]);return r;}
    static String key(Map<String,Object> r){return t(r,"personal")+"|"+t(r,"numero")+"|"+t(r,"numPeriodo");}
    static BigDecimal sum(List<Map<String,Object>> a,String campo){BigDecimal z=Z;for(Map<String,Object> r:a)z=z.add(n(r,campo));return z;}
    static Map<String,Map<String,Object>> index(List<Map<String,Object>> rows,String k){Map<String,Map<String,Object>> x=new HashMap<>();for(Map<String,Object> r:rows)x.put(t(r,k),r);return x;}
    static Map<String,List<Map<String,Object>>> group(List<Map<String,Object>> rows){
        Map<String,List<Map<String,Object>>> x=new LinkedHashMap<>();for(Map<String,Object> r:rows)x.computeIfAbsent(key(r),k->new ArrayList<>()).add(r);return x;
    }
    static boolean eq(BigDecimal a,BigDecimal b){return a.compareTo(b)==0;}
    static boolean match(String personal,Map<String,Object> r){return personal.isEmpty()||personal.equals(t(r,"personal"));}
    public Map<String,Object> planilla(String e,int p){
        List<Map<String,Object>> rows=repo.planilla(e,p,"B");
        Map<String,Map<String,Object>> workers=new LinkedHashMap<>();
        for(Map<String,Object> r:rows){
            String k=t(r,"personal");
            Map<String,Object> w=workers.computeIfAbsent(k,x->m("personal",k,"dni",t(r,"dni"),"trabajador",t(r,"trabajador"),"registros",0,
                "remuneraciones",Z,"descuentos",Z,"aportes",Z,"neto",Z));
            w.put("registros",((Integer)w.get("registros"))+1);
            for(String c:Arrays.asList("remuneraciones","descuentos","aportes","neto"))w.put(c,n(w,c).add(n(r,c)));
        }
        List<Map<String,Object>> list=new ArrayList<>(workers.values());
        return m("trabajadores",list,"totales",m("trabajadores",list.size(),"remuneraciones",sum(list,"remuneraciones"),"descuentos",sum(list,"descuentos"),"aportes",sum(list,"aportes"),"neto",sum(list,"neto")));
    }
    public Map<String,Object> detalle(String e,int p,String personal){
        List<Map<String,Object>> conceptos=new ArrayList<>(), resumen=new ArrayList<>();
        for(Map<String,Object> r:repo.planilla(e,p,"B"))if(match(personal,r))resumen.add(r);
        for(Map<String,Object> r:repo.conceptos(e,p))if(match(personal,r)){
            String tipo=t(r,"tipo");
            r.put("categoria","2".equals(tipo)?"HABERES":("3".equals(tipo)||"4".equals(tipo))?"DESCUENTOS":"5".equals(tipo)?"APORTES":"INFORMATIVO");
            conceptos.add(r);
        }
        return m("resumen",resumen,"conceptos",conceptos);
    }
    private static final Map<String,String> MAPEO=new HashMap<>();
    static {
        String[] a={"R1010:01001","R1260:01001","R1020:01006","R1070:01004","R1090:01005","R3522:01005","R1300:01022","R3490:01043","R1120:01011","R1430:01015","R1680:01047",
            "D3212:02043","D3222:02025","D3280:02030","D4010:02010","D4071:02010","D4250:02010","D3180:02011","D3259:02009","D4088:02023",
            "T3010:02002","T3080:02007","E5010:03001","E5030:03004","E5060:03002"};
        for(String x:a){String[] y=x.split(":");MAPEO.put(y[0],y[1]);}
    }
    static String mapear(String c,String afp,String dni,int periodo){
        if(Arrays.asList("T3020","T3030","T3040").contains(c)){
            switch(afp){
                case "000001":return "02020";case "000002":return "02005";case "000003":return "02004";case "000005":return "02006";default:return "";
            }
        }
        // Excepciones verificadas únicamente en la conciliación de marzo 2026.
        // No se extrapolan a otros trabajadores ni meses.
        if("D4084".equals(c)&&periodo==202603){
            if("15589767".equals(dni))return "02010";
            if(Arrays.asList("48384998","71448780","72796756").contains(dni))return "02023";
        }
        return MAPEO.getOrDefault(c,"");
    }
    private static String sufijo(String c){
        if(Arrays.asList("62110001","62110002","62110006","62110010","62120001","62140001","62150001").contains(c))return "0031";
        if(Arrays.asList("62210011","62210012","62210014").contains(c))return "0032";
        if(Arrays.asList("62710001","62730001","62740001").contains(c))return "0037";
        if("62910001".equals(c))return "0039";
        return "";
    }
    private static void alerta(List<Map<String,Object>> alertas,Map<String,Object> w,String msg){
        alertas.add(m("personal",t(w,"personal"),"dni",t(w,"dni"),"trabajador",t(w,"trabajador"),"mensaje",msg));
    }
    private static Map<String,Object> linea(Map<String,Object> w,String tipo,String cuenta,String glosa,Object aux,String centro,BigDecimal debe,BigDecimal haber,int item,Integer padre){
        return m("personal",t(w,"personal"),"dni",t(w,"dni"),"trabajador",t(w,"trabajador"),"tipo",tipo,"cuenta",cuenta,"glosa",glosa,
            "auxiliar",aux,"centro",centro,"debe",debe,"haber",haber,"item",item,"itemNaturaleza",padre);
    }
    private static void cargo(List<Map<String,Object>> out,List<Map<String,Object>> alerts,Map<String,Object> w,
        String cuenta,String glosa,BigDecimal monto,boolean aporte,Map<String,Object> aux,Map<String,Object> cc){
        if(monto.signum()==0)return;
        String suf=sufijo(cuenta), centro=t(cc,"centro"), pref=t(cc,"prefijo");
        Object a=aporte?0:aux.get("auxiliar");
        int item=out.size()+1;
        out.add(linea(w,"NATURALEZA",cuenta,glosa,a,suf.isEmpty()?"00":centro,monto,Z,item,null));
        if(!suf.isEmpty()){
            if(pref.length()!=4||n(cc,"cantidad").intValue()!=1||n(cc,"encontrados").intValue()!=1){
                alerta(alerts,w,"Centro contable inexistente o múltiple: "+cuenta+". Destino no simulado.");return;
            }
            out.add(linea(w,"DESTINO",pref+suf,glosa,a,centro,monto,Z,out.size()+1,item));
            out.add(linea(w,"DESTINO","79110001",glosa,a,"00",Z,monto,out.size()+1,item));
        }else if(cuenta.startsWith("6"))alerta(alerts,w,"Destino no definido para "+cuenta);
    }
    private static void abono(List<Map<String,Object>> out,Map<String,Object> w,String c,String glosa,Object aux,BigDecimal monto){
        if(monto.signum()!=0)out.add(linea(w,"NATURALEZA",c,glosa,aux,"00",Z,monto,out.size()+1,null));
    }
    private static Map<String,Object> vacio(){return Collections.emptyMap();}
    private static Map<String,Object> get(Map<String,Map<String,Object>> x,String k){return x.getOrDefault(k,vacio());}
    private static void marcarConfig(List<Map<String,Object>> a,Map<String,Object> w,Map<String,Object> aux,Map<String,Object> cc){
        if(n(aux,"cantidad").intValue()!=1)alerta(a,w,"Auxiliar contable ausente o múltiple.");
        if("ACTUAL".equals(t(cc,"origen")))alerta(a,w,"Centro de costo actual: validar que corresponda al período.");
    }
    public Map<String,Object> asiento(String e,String sig,int p,String tipo,String personal){
        List<Map<String,Object>> out=new ArrayList<>(), alerts=new ArrayList<>(), base=new ArrayList<>(), hist;
        Map<String,Map<String,Object>> aux=index(repo.auxiliares(),"dni"), cc=index(repo.centros(sig,p),"dni");
        int sub;
        if("normal".equals(tipo)){
            sub=1;
            Map<String,Map<String,Object>> cat=new HashMap<>();
            for(Map<String,Object> r:repo.catalogo())cat.put(t(r,"tipo")+t(r,"codigo"),r);
            Map<String,List<Map<String,Object>>> detail=group(repo.conceptos(e,p));
            Set<String> vistos=new HashSet<>();
            for(Map<String,Object> w:repo.planilla(e,p,"B")){
                if(!match(personal,w))continue;
                if(!vistos.add(key(w))){alerta(alerts,w,"Clave de planilla duplicada; revisar registros.");continue;}
                Map<String,Object> a=get(aux,t(w,"dni")), c=get(cc,t(w,"dni"));
                marcarConfig(alerts,w,a,c);
                List<Map<String,Object>> det=detail.getOrDefault(key(w),Collections.emptyList());
                BigDecimal rem=Z, desc=Z, ap=Z, excl=Z;
                boolean subsidio=det.stream().anyMatch(r->"R1270".equals(t(r,"concepto"))&&n(r,"monto").signum()!=0);
                if(subsidio)alerta(alerts,w,"Subsidio de maternidad: requiere asiento separado y revisión de retenciones. No se simula el bloque de remuneración.");
                if(det.isEmpty()&&n(w,"remuneraciones").signum()!=0)alerta(alerts,w,"No se encontraron conceptos.");
                for(Map<String,Object> r:det){
                    String cod=t(r,"concepto"), gl=t(r,"nombre"), tip=t(r,"tipo");BigDecimal v=n(r,"monto");
                    if(v.signum()==0||!Arrays.asList("2","3","4","5").contains(tip)||!"S".equals(t(r,"asiento")))continue;
                    if(subsidio&&!"5".equals(tip))continue;
                    if(v.signum()<0){alerta(alerts,w,"Importe negativo de "+cod+" requiere tratamiento.");continue;}
                    if("E5050".equals(cod)){excl=excl.add(v);alerta(alerts,w,"SCTR pensión fuera de distribución: S/ "+v+". Validar asiento separado.");continue;}
                    if("D4012".equals(cod)){abono(out,w,"41150001",gl,a.get("auxiliar"),v);desc=desc.add(v);continue;}
                    String codigo=mapear(cod,t(w,"afp"),t(w,"dni"),p);
                    Map<String,Object> ct=get(cat,codigo);
                    String cuenta=t(ct,"cuenta");
                    if(cuenta.length()!=8||n(ct,"cantidad").intValue()!=1){alerta(alerts,w,"Concepto sin cuenta única: "+cod+" "+gl+" S/ "+v);continue;}
                    if(codigo.startsWith("01")){cargo(out,alerts,w,cuenta,gl,v,false,a,c);rem=rem.add(v);}
                    else if(codigo.startsWith("02")){abono(out,w,cuenta,gl,a.get("auxiliar"),v);desc=desc.add(v);}
                    else if(codigo.startsWith("03")){
                        cargo(out,alerts,w,cuenta,gl,v,true,a,c);
                        String contra="03001".equals(codigo)?"40310001":"03002".equals(codigo)?"40310002":"40390004";
                        abono(out,w,contra,gl,0,v);ap=ap.add(v);
                    }
                }
                if(!subsidio){
                    BigDecimal neto=rem.subtract(desc);
                    if(neto.signum()<0)alerta(alerts,w,"Neto negativo; no generar abono negativo.");
                    else abono(out,w,"41110001","REMUNERACIONES POR PAGAR",a.get("auxiliar"),neto);
                    if(!eq(rem,n(w,"remuneraciones"))||!eq(desc,n(w,"descuentos"))||!eq(neto,n(w,"neto")))alerta(alerts,w,"Montos del detalle mapeado no coinciden con resumen ERH.");
                }
                if(!eq(ap.add(excl),n(w,"aportes")))alerta(alerts,w,"Aportes del detalle no coinciden con resumen ERH (incluido SCTR pensión).");
                base.add(m("personal",t(w,"personal"),"dni",t(w,"dni"),"trabajador",t(w,"trabajador"),"remuneraciones",rem,"descuentos",desc,"aportes",ap,"neto",rem.subtract(desc),"sctrPendiente",excl));
            }
        } else {
            sub="grat".equals(tipo)?2:"vac".equals(tipo)?3:4;
            String clase=sub==2?"N":sub==3?"T":"S", gasto=sub==2?"62140001":sub==3?"62150001":"62910001", pasivo=sub==2?"41140001":sub==3?"41150001":"41510001";
            List<Map<String,Object>> source=repo.provisiones(e,p);
            Map<String,List<Map<String,Object>>> grouped=group(source);
            for(List<Map<String,Object>> rows:grouped.values()){
                Map<String,Object> w=rows.get(0);if(!match(personal,w))continue;
                Map<String,BigDecimal> values=new HashMap<>();
                boolean pertenece=false;
                for(Map<String,Object> r:rows)if(clase.equals(t(r,"clase"))||"L".equals(t(r,"clase"))){
                    if(clase.equals(t(r,"clase")))pertenece=true;
                    values.merge(t(r,"concepto"),n(r,"monto"),BigDecimal::add);
                }
                if(!pertenece){
                    if(!values.isEmpty())alerta(alerts,w,"Liquidación sin proceso de provisión asociado; revisar.");
                    continue;
                }
                BigDecimal mes=values.getOrDefault(sub==2?"R2005":sub==3?"R2105":"R1905",Z);
                BigDecimal bon=sub==2?values.getOrDefault("R2205",Z):Z;
                BigDecimal anterior=values.getOrDefault(sub==3?"R2104":"R1904",Z);
                BigDecimal liquidado=sub==3?values.getOrDefault("R4011",Z).add(values.getOrDefault("R4012",Z)):
                    sub==4?values.getOrDefault("R3010",Z).add(values.getOrDefault("R3011",Z)):Z;
                BigDecimal ajuste=Z;
                // Solo se replica el tratamiento comprobado: provisión cero, liquidación > 0, pendiente positivo.
                if(sub!=2&&liquidado.signum()>0){
                    if(mes.signum()==0&&values.containsKey(sub==3?"R2104":"R1904")&&liquidado.compareTo(anterior)>0){
                        ajuste=liquidado.subtract(anterior);alerta(alerts,w,"Ajuste por cese calculado de liquidación menos provisión anterior; validar.");
                    }else alerta(alerts,w,"Liquidación con tratamiento no confirmado; ajuste no incorporado.");
                }
                if(sub==2&&values.getOrDefault("R3032",Z).signum()!=0)alerta(alerts,w,"Ajuste R3032 pendiente de validar; no incorporado.");
                BigDecimal total=mes.add(bon).add(ajuste);
                base.add(m("personal",t(w,"personal"),"dni",t(w,"dni"),"trabajador",t(w,"trabajador"),"base",values.getOrDefault(sub==2?"R2000":sub==3?"R2100":"R1900",Z),
                    "provision",mes,"bonificacion",bon,"ajuste",ajuste,"total",total));
                if(total.signum()==0)continue;
                if(total.signum()<0){alerta(alerts,w,"Provisión negativa: tratamiento pendiente.");continue;}
                Map<String,Object> a=get(aux,t(w,"dni")), c=get(cc,t(w,"dni"));
                marcarConfig(alerts,w,a,c);
                cargo(out,alerts,w,gasto,"PROVISIÓN "+tipo.toUpperCase(Locale.ROOT),total,false,a,c);
                // Contrapartida por trabajador para trazabilidad, no equivale al auxiliar consolidado real.
                abono(out,w,pasivo,"PROVISIÓN POR PAGAR (desglose)",null,total);
            }
        }
        hist=repo.historico(sig,p,sub);
        // El histórico se concilia a nivel mensual, no se atribuyen aportes de auxiliar 0 por DNI.
        List<Map<String,Object>> comparacion=personal.isEmpty()?comparar(out,hist):Collections.emptyList();
        List<Map<String,Object>> nat=new ArrayList<>(),dest=new ArrayList<>();
        for(Map<String,Object> r:out)("NATURALEZA".equals(t(r,"tipo"))?nat:dest).add(r);
        return m("naturaleza",nat,"destino",dest,"base",base,"alertas",alerts,"comparacion",comparacion,
            "historico",personal.isEmpty()?hist:Collections.emptyList(),"totales",m("debe",sum(out,"debe"),"haber",sum(out,"haber"),"diferencia",sum(out,"debe").subtract(sum(out,"haber"))),
            "estado",out.isEmpty()?"SIN LINEAS":alerts.isEmpty()&&eq(sum(out,"debe"),sum(out,"haber"))?"CUADRA - SIMULACION":"REVISAR - SIMULACION");
    }
    private static List<Map<String,Object>> comparar(List<Map<String,Object>> sim,List<Map<String,Object>> real){
        Map<String,Map<String,Object>> x=new TreeMap<>();
        for(int i=0;i<2;i++)for(Map<String,Object> r:i==0?sim:real){
            String tipo=t(r,"tipo"), cuenta=t(r,"cuenta"), k=tipo+"|"+cuenta;
            Map<String,Object> q=x.computeIfAbsent(k,y->m("tipo",tipo,"cuenta",cuenta,"debeSimulado",Z,"haberSimulado",Z,"debeReal",Z,"haberReal",Z));
            String d=i==0?"debeSimulado":"debeReal",h=i==0?"haberSimulado":"haberReal";q.put(d,n(q,d).add(n(r,"debe")));q.put(h,n(q,h).add(n(r,"haber")));
        }
        for(Map<String,Object> r:x.values()){r.put("diferenciaDebe",n(r,"debeSimulado").subtract(n(r,"debeReal")));r.put("diferenciaHaber",n(r,"haberSimulado").subtract(n(r,"haberReal")));}
        return new ArrayList<>(x.values());
    }
    public Map<String,Object> cancelaciones(String e,String sig,int p){
        List<Map<String,Object>> a=repo.planilla(e,p,"A"), b=repo.planilla(e,p,"B"), hist=repo.pagos(sig,p);
        Map<String,Map<String,Object>> pagos=new LinkedHashMap<>();
        for(Map<String,Object> r:hist){
            String id=t(r,"asiento");
            Map<String,Object> q=pagos.computeIfAbsent(id,k->m("asiento",id,"fecha",r.get("fecha"),"glosa",t(r,"glosaAsiento"),"movimiento",t(r,"movimiento"),"quincena",Z,"sueldo",Z,"debe",Z,"haber",Z,"banco",new TreeSet<String>(),"detalle",new ArrayList<Map<String,Object>>()));
            @SuppressWarnings("unchecked") List<Map<String,Object>> det=(List<Map<String,Object>>)q.get("detalle");det.add(r);
            for(String c:Arrays.asList("debe","haber"))q.put(c,n(q,c).add(n(r,c)));
            if("14120001".equals(t(r,"cuenta")))q.put("quincena",n(q,"quincena").add(n(r,"debe")).subtract(n(r,"haber")));
            if("41110001".equals(t(r,"cuenta")))q.put("sueldo",n(q,"sueldo").add(n(r,"debe")).subtract(n(r,"haber")));
            if(t(r,"cuenta").startsWith("104")){ @SuppressWarnings("unchecked") Set<String> bancos=(Set<String>)q.get("banco");bancos.add(t(r,"cuenta")); }
        }
        List<Map<String,Object>> rows=new ArrayList<>();
        for(Map<String,Object> r:pagos.values())if(n(r,"quincena").signum()!=0||n(r,"sueldo").signum()!=0)rows.add(r);
        BigDecimal esperA=Z,esperB=Z;
        for(Map<String,Object> r:a)if(n(r,"neto").signum()>0)esperA=esperA.add(n(r,"neto"));
        for(Map<String,Object> r:b)if(n(r,"neto").signum()>0)esperB=esperB.add(n(r,"neto"));
        List<Map<String,Object>> resumen=new ArrayList<>();
        resumen.add(m("tipo","ADELANTO QUINCENAL","esperado",esperA,"registrado",sum(rows,"quincena"),"diferencia",esperA.subtract(sum(rows,"quincena"))));
        resumen.add(m("tipo","PAGO DE SUELDOS","esperado",esperB,"registrado",sum(rows,"sueldo"),"diferencia",esperB.subtract(sum(rows,"sueldo"))));
        return m("resumen",resumen,"pagos",rows);
    }
}
