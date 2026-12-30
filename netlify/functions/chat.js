exports.handler = async (event) => {
  if (event.httpMethod !== "POST") {
    return {
      statusCode: 405,
      body: "Method Not Allowed"
    };
  }

  return {
    statusCode: 200,
    body: JSON.stringify({
      reply: "Салом! Ман JARVIS ҳастам. Чӣ кӯмак лозим аст?"
    })
  };
};
