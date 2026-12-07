public class FoodRequest {
    String id,recipientId,donationId,requiredDate,purpose,status,date; double quantity;
    FoodRequest(String...p){id=p[0];recipientId=p[1];donationId=p[2];quantity=Double.parseDouble(p[3]);date=p[4];requiredDate=p[5];purpose=p[6];status=p[7];}
    String encode(){return String.join("|",User.enc(id),User.enc(recipientId),User.enc(donationId),Double.toString(quantity),User.enc(date),User.enc(requiredDate),User.enc(purpose),User.enc(status));}
    static FoodRequest decode(String s){String[]p=s.split("\\|",-1);return new FoodRequest(User.dec(p[0]),User.dec(p[1]),User.dec(p[2]),p[3],User.dec(p[4]),User.dec(p[5]),User.dec(p[6]),User.dec(p[7]));}
    public String toString(){return id+" | donation "+donationId+" | quantity "+quantity+" | "+date+" | "+status+" | "+purpose;}
}
