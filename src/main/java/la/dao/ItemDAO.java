package la.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import la.bean.ItemBean;

public class ItemDAO {
	// URL、ユーザ名、パスワードの準備
	private String url = "jdbc:postgresql:sample";
	private String user = "student";
	private String pass = "himitu";
	
	public ItemDAO() throws DAOException //throw new DAOException("ドライバの登録に失敗しました。");
	{
		try {
			// JDBCドライバの登録
			Class.forName("org.postgresql.Driver");
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
			throw new DAOException("ドライバの登録に失敗しました。");
		}
	}

	public List<ItemBean> findAll() throws DAOException //throw new DAOException("レコードの取得に失敗しました。");
	{
		// SQL文の作成
		String sql = "SELECT * FROM item";//実行するSQLの設定
		
		try (// データベースへの接続
			 Connection con = DriverManager.getConnection(url, user, pass);
			 // PreparedStatementオブジェクトの取得
			//url,user,passを引数にして実行するメソッド
			 PreparedStatement st = con.prepareStatement(sql);
			 // SQLの実行
			 ResultSet rs = st.executeQuery();) {
			// 結果の取得
			List<ItemBean> list = new ArrayList<ItemBean>();
			while (rs.next()) {//取得したデータの表示。取得したデータが終わるまで回す。
				int code = rs.getInt("code");
				//getした"code"をint型のcodeのキーで紐づけ
				String name = rs.getString("name");
				int price = rs.getInt("price");
				ItemBean bean = new ItemBean(code, name, price);
				//beanを初期化する
				list.add(bean);
				//listにぶち込む
			}
			// 商品一覧をListとして返す
			return list;//返り値であるList<ItemBean>
		} catch (SQLException e) {//DBに接続するとエラーが出るので、catchする
			e.printStackTrace();
			throw new DAOException("レコードの取得に失敗しました。");
		}
	}
}