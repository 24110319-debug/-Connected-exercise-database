<%-- Web Pages/thanks.jsp --%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="utf-8">
    <title>Murach's Java Servlets and JSP</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/main.css?v=2" type="text/css"/>
</head>
<body>
    <h1>Thanks for joining our email list</h1>
    <p>Here is the information that you entered:</p>

    <table class="user-details">
        <tr>
            <th scope="row">Email:</th>
            <td>${user.email}</td>
        </tr>
        <tr>
            <th scope="row">First Name:</th>
            <td>${user.firstName}</td>
        </tr>
        <tr>
            <th scope="row">Last Name:</th>
            <td>${user.lastName}</td>
        </tr>
    </table>

    <form action="emailList" method="get" id="return-form">
        <input type="hidden" name="action" value="join">
        <input type="submit" value="Return">
    </form>
</body>
</html>