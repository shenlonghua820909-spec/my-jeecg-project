import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSON;
import java.util.ArrayList;

public class TestPage {
    public static void main(String[] args) {
        Page<JSONObject> page = new Page<>(1, 10);
        page.setTotal(2113);
        ArrayList<JSONObject> list = new ArrayList<>();
        for(int i=0; i<10; i++) list.add(new JSONObject());
        page.setRecords(list);
        System.out.println(JSON.toJSONString(page));
    }
}
