<?php
ini_set('display_errors', 1);
error_reporting(E_ALL);
header("Content-Type: application/json");

// conexão com banco
require_once "conection.php";

if ($conn->connect_error) {

    http_response_code(500);

    echo json_encode([
        "error" => "Erro conexão"
    ]);

    exit;
}

// pega body json
$data = json_decode(
    file_get_contents("php://input"),
    true
);

// valida
if (!$data) {

    http_response_code(400);

    echo json_encode([
        "error" => "JSON inválido"
    ]);

    exit;
}

// dados
$description = $data["description"];
$amount = $data["amount"];
$date = $data["date"];
$type = $data["type"];

// sql
$sql = "
INSERT INTO transactions
(
    description,
    amount,
    date,
    type
)
VALUES
(
    ?,
    ?,
    ?,
    ?
)
";

// prepare
$stmt = $conn->prepare($sql);

$stmt->bind_param(
    "sdss",
    $description,
    $amount,
    $date,
    $type
);

// executa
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