<?php

ini_set('display_errors', 1);
error_reporting(E_ALL);

header("Content-Type: application/json");

// conexão com banco
require_once "conection.php";

if ($conn->connect_error) {

    http_response_code(500);

    echo json_encode([
        "error" => $conn->connect_error
    ]);

    exit;
}

$data = json_decode(
    file_get_contents("php://input"),
    true
);

$id = $data["id"];

$sql = "
DELETE FROM transactions
WHERE id = ?
";

$stmt = $conn->prepare($sql);

$stmt->bind_param("i", $id);

if ($stmt->execute()) {

    echo json_encode([
        "success" => true
    ]);

} else {

    http_response_code(500);

    echo json_encode([
        "error" => $stmt->error
    ]);
}

$stmt->close();
$conn->close();