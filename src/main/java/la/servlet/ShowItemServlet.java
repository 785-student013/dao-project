package la.servlet;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import la.bean.CategoryBean;
import la.bean.ItemBean;
import la.dao.DAOException;
import la.dao.ItemDAO;

@WebServlet("/ShowItemServlet")
public class ShowItemServlet extends HttpServlet {

	protected void doGet(HttpServletRequest request,
			HttpServletResponse response) throws ServletException, IOException {
		try {
			// パラメータの解析
			String action = request.getParameter("action");
			if (action == null || action.length() == 0 || action.equals("top")) {
				// topまたはパラメータなしの場合はトップページを表示 
				gotoPage(request, response, "/top.jsp");
			} 
			
			else if ("detail".equals(action)) {

				String codeString = request.getParameter("code");

				int key = Integer.parseInt(codeString);

				ItemDAO dao = new ItemDAO();
				ItemBean list = dao.findByPrimaryKey(key);
				request.setAttribute("item", list);
				gotoPage(request, response, "/item.jsp");
			} 
			
			else if ("search".equals(action)) {
				String keyword = request.getParameter("keyword");
				ItemDAO dao = new ItemDAO();
				List<ItemBean> list = dao.findByName(keyword);
				int count = dao.countByName(keyword);
				request.setAttribute("item", list);
				request.setAttribute("count", count);
				gotoPage(request, response, "/list.jsp");
			} 
			
			else if (action.equals("list")) {
				int categoryCode = Integer.parseInt(request.getParameter("categorycode"));
				int pagenum = Integer.parseInt(request.getParameter("sheet"));
				
				ItemDAO dao = new ItemDAO();
				//List<ItemBean> list = dao.findByCategory(categoryCode);
				int count = dao.countByCategory(categoryCode);
				int maxpage= count/10;
				int maxcheck=count%10;
				if(maxcheck!=0) {
					maxpage++;
				}
				List<ItemBean> list = dao.pagenation(categoryCode,pagenum);
				
				request.setAttribute("categorycode",categoryCode);
				request.setAttribute("maxpage", maxpage);
				request.setAttribute("item", list);
				request.setAttribute("count", count);
				gotoPage(request, response, "/list.jsp");
			
			} else {
				request.setAttribute("message", "正しく操作してください。");
				gotoPage(request, response, "/errInternal.jsp");
			}
			
		} catch (DAOException e) {
			e.printStackTrace();
			request.setAttribute("message", "内部エラーが発生しました。");
			gotoPage(request, response, "/errInternal.jsp");
		}
	}

	private void gotoPage(HttpServletRequest request,
			HttpServletResponse response, String page) throws ServletException,
			IOException {
		RequestDispatcher rd = request.getRequestDispatcher(page);
		rd.forward(request, response);
	}

	public void init() throws ServletException {
		try {
			// カテゴリ一覧は最初にアプリケーションスコープへ入れる
			ItemDAO dao = new ItemDAO();
			List<CategoryBean> list = dao.findAllCategory();
			getServletContext().setAttribute("categories", list);//アプリケーションスコープにカテゴリリストを登録
		} catch (DAOException e) {
			e.printStackTrace();
			throw new ServletException();
		}
	}

	protected void doPost(HttpServletRequest request,
			HttpServletResponse response) throws ServletException, IOException {
		doGet(request, response);
	}
}