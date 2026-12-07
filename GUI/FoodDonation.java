import java.time.*;

public class FoodDonation {
    String id, donorId, name, category, description, unit, prep, expiry, pickup, time, notes, created, status; double quantity;
    public FoodDonation(String... p){id=p[0];donorId=p[1];name=p[2];category=p[3];description=p[4];quantity=Double.parseDouble(p[5]);unit=p[6];prep=p[7];expiry=p[8];pickup=p[9];time=p[10];notes=p[11];created=p[12];status=p[13];}
    public String getId(){return id;} public String getName(){return name;} public double getQuantity(){return quantity;} public String getStatus(){return status;}
    public boolean eligible(){try{return status.equals("Available")&&LocalDate.parse(expiry).isAfter(LocalDate.now().minusDays(1))&&quantity>0;}catch(Exception e){return false;}}
    String encode(){return String.join("|", enc(id),enc(donorId),enc(name),enc(category),enc(description),Double.toString(quantity),enc(unit),enc(prep),enc(expiry),enc(pickup),enc(time),enc(notes),enc(created),enc(status));}
    static FoodDonation decode(String s){String[]p=s.split("\\|",-1);return new FoodDonation(dec(p[0]),dec(p[1]),dec(p[2]),dec(p[3]),dec(p[4]),p[5],dec(p[6]),dec(p[7]),dec(p[8]),dec(p[9]),dec(p[10]),dec(p[11]),dec(p[12]),dec(p[13]));}
    private static String enc(String s){return User.enc(s);} private static String dec(String s){return User.dec(s);}
    public String toString(){return id+" | "+name+" ("+category+") | "+quantity+" "+unit+" | prep "+prep+" | best before "+expiry+" | "+pickup+" | "+status;}
}
